package com.hyperopt.util;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;

public final class OcclusionCache {

    private static final long CACHE_TTL_MS = 80L;
    private static final int MAX_CACHE_SIZE = 4096;

    private static final Map<Integer, CacheEntry> ENTITY_CACHE = new HashMap<>();
    private static final Map<Long, CacheEntry> BLOCK_CACHE = new HashMap<>();

    private static final class CacheEntry {
        boolean occluded;
        long timestamp;

        CacheEntry(boolean occluded, long timestamp) {
            this.occluded = occluded;
            this.timestamp = timestamp;
        }
    }

    public static boolean isEntityOccluded(Entity entity, double camX, double camY, double camZ) {
        World world = entity.world;
        if (world == null) return false;

        long now = System.currentTimeMillis();
        int id = entity.getEntityId();
        CacheEntry entry = ENTITY_CACHE.get(id);
        if (entry != null && (now - entry.timestamp) < CACHE_TTL_MS) {
            return entry.occluded;
        }

        if (ENTITY_CACHE.size() > MAX_CACHE_SIZE) {
            ENTITY_CACHE.clear();
        }

        Vec3d start = new Vec3d(camX, camY, camZ);
        AxisAlignedBB box = entity.getEntityBoundingBox();

        double centerX = (box.minX + box.maxX) * 0.5;
        double centerY = (box.minY + box.maxY) * 0.5;
        double centerZ = (box.minZ + box.maxZ) * 0.5;

        boolean occluded = isLineBlocked(world, start, new Vec3d(centerX, centerY, centerZ))
            && isLineBlocked(world, start, new Vec3d(centerX, box.maxY, centerZ));

        ENTITY_CACHE.put(id, new CacheEntry(occluded, now));
        return occluded;
    }

    public static boolean isBlockPosOccluded(World world, BlockPos pos, double camX, double camY, double camZ) {
        if (world == null) return false;

        long now = System.currentTimeMillis();
        long key = pos.toLong();
        CacheEntry entry = BLOCK_CACHE.get(key);
        if (entry != null && (now - entry.timestamp) < CACHE_TTL_MS) {
            return entry.occluded;
        }

        if (BLOCK_CACHE.size() > MAX_CACHE_SIZE) {
            BLOCK_CACHE.clear();
        }

        Vec3d start = new Vec3d(camX, camY, camZ);
        Vec3d target = new Vec3d(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);

        RayTraceResult hit = world.rayTraceBlocks(start, target, false, true, false);
        boolean occluded = hit != null && hit.typeOfHit == RayTraceResult.Type.BLOCK && !pos.equals(hit.getBlockPos());

        BLOCK_CACHE.put(key, new CacheEntry(occluded, now));
        return occluded;
    }

    private static boolean isLineBlocked(World world, Vec3d start, Vec3d end) {
        RayTraceResult hit = world.rayTraceBlocks(start, end, false, true, false);
        return hit != null && hit.typeOfHit == RayTraceResult.Type.BLOCK;
    }
}
