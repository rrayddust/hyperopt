package com.hyperopt.mixin;

import com.hyperopt.config.HyperOptConfig;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public abstract class MixinWorldLighting {

    @Shadow @Final public WorldProvider provider;
    @Shadow int[] lightUpdateBlockList;

    @Shadow public abstract boolean isAreaLoaded(BlockPos center, int radius, boolean allowEmpty);
    @Shadow public abstract Chunk getChunk(int chunkX, int chunkZ);

    @Unique
    private static final int[][] HYPEROPT_DIRS = {
        {1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}
    };

    @Inject(method = "checkLightFor", at = @At("HEAD"), cancellable = true)
    private void hyperopt$fastCheckLightFor(EnumSkyBlock lightType, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (!HyperOptConfig.fastLighting) return;

        if (lightType == EnumSkyBlock.SKY && !this.provider.hasSkyLight()) {
            cir.setReturnValue(false);
            return;
        }

        int originY = pos.getY();
        if (originY < 0 || originY >= 256 || !this.isAreaLoaded(pos, 17, false)) {
            cir.setReturnValue(false);
            return;
        }

        int originX = pos.getX();
        int originZ = pos.getZ();
        int readIdx = 0;
        int writeIdx = 0;

        Chunk[] chunkCache = new Chunk[] { this.getChunk(originX >> 4, originZ >> 4) };
        BlockPos.PooledMutableBlockPos mutablePos = BlockPos.PooledMutableBlockPos.retain(originX, originY, originZ);

        try {
            int oldLight = chunkCache[0].getLightFor(lightType, mutablePos);
            int rawLight = hyperopt$getRawLightFast(lightType, originX, originY, originZ, mutablePos, chunkCache);

            if (rawLight > oldLight) {
                this.lightUpdateBlockList[writeIdx++] = 133152;
            } else if (rawLight < oldLight) {
                this.lightUpdateBlockList[writeIdx++] = 133152 | (oldLight << 18);

                while (readIdx < writeIdx) {
                    int packed = this.lightUpdateBlockList[readIdx++];
                    int x = (packed & 63) - 32 + originX;
                    int y = ((packed >> 6) & 63) - 32 + originY;
                    int z = ((packed >> 12) & 63) - 32 + originZ;
                    int expected = (packed >> 18) & 15;

                    mutablePos.setPos(x, y, z);
                    Chunk chunk = hyperopt$getChunkCached(x >> 4, z >> 4, chunkCache);
                    if (chunk.getLightFor(lightType, mutablePos) == expected) {
                        chunk.setLightFor(lightType, mutablePos, 0);
                        if (expected > 0) {
                            int dist = MathHelper.abs(x - originX) + MathHelper.abs(y - originY) + MathHelper.abs(z - originZ);
                            if (dist < 17) {
                                for (int[] dir : HYPEROPT_DIRS) {
                                    int nx = x + dir[0];
                                    int ny = y + dir[1];
                                    int nz = z + dir[2];
                                    if (ny < 0 || ny >= 256) continue;

                                    mutablePos.setPos(nx, ny, nz);
                                    Chunk nChunk = hyperopt$getChunkCached(nx >> 4, nz >> 4, chunkCache);
                                    int opacity = Math.max(1, nChunk.getBlockState(mutablePos).getLightOpacity((World) (Object) this, mutablePos));
                                    int nLight = nChunk.getLightFor(lightType, mutablePos);

                                    if (nLight == expected - opacity && writeIdx < this.lightUpdateBlockList.length) {
                                        this.lightUpdateBlockList[writeIdx++] =
                                            (nx - originX + 32)
                                            | ((ny - originY + 32) << 6)
                                            | ((nz - originZ + 32) << 12)
                                            | ((expected - opacity) << 18);
                                    }
                                }
                            }
                        }
                    }
                }
                readIdx = 0;
            }

            while (readIdx < writeIdx) {
                int packed = this.lightUpdateBlockList[readIdx++];
                int x = (packed & 63) - 32 + originX;
                int y = ((packed >> 6) & 63) - 32 + originY;
                int z = ((packed >> 12) & 63) - 32 + originZ;

                mutablePos.setPos(x, y, z);
                Chunk chunk = hyperopt$getChunkCached(x >> 4, z >> 4, chunkCache);
                int currentLight = chunk.getLightFor(lightType, mutablePos);
                int targetLight = hyperopt$getRawLightFast(lightType, x, y, z, mutablePos, chunkCache);

                if (targetLight != currentLight) {
                    mutablePos.setPos(x, y, z);
                    chunk.setLightFor(lightType, mutablePos, targetLight);

                    if (targetLight > currentLight) {
                        int dist = MathHelper.abs(x - originX) + MathHelper.abs(y - originY) + MathHelper.abs(z - originZ);
                        if (dist < 17 && writeIdx < this.lightUpdateBlockList.length - 6) {
                            for (int[] dir : HYPEROPT_DIRS) {
                                int nx = x + dir[0];
                                int ny = y + dir[1];
                                int nz = z + dir[2];
                                if (ny < 0 || ny >= 256) continue;

                                mutablePos.setPos(nx, ny, nz);
                                Chunk nChunk = hyperopt$getChunkCached(nx >> 4, nz >> 4, chunkCache);
                                if (nChunk.getLightFor(lightType, mutablePos) < targetLight) {
                                    this.lightUpdateBlockList[writeIdx++] =
                                        (nx - originX + 32)
                                        | ((ny - originY + 32) << 6)
                                        | ((nz - originZ + 32) << 12);
                                }
                            }
                        }
                    }
                }
            }
        } finally {
            mutablePos.release();
        }

        cir.setReturnValue(true);
    }

    @Unique
    private Chunk hyperopt$getChunkCached(int cx, int cz, Chunk[] cache) {
        Chunk c = cache[0];
        if (c.x == cx && c.z == cz) {
            return c;
        }
        c = this.getChunk(cx, cz);
        cache[0] = c;
        return c;
    }

    @Unique
    private int hyperopt$getRawLightFast(
        EnumSkyBlock lightType,
        int x, int y, int z,
        BlockPos.PooledMutableBlockPos mutablePos,
        Chunk[] chunkCache
    ) {
        mutablePos.setPos(x, y, z);
        Chunk centerChunk = hyperopt$getChunkCached(x >> 4, z >> 4, chunkCache);

        if (lightType == EnumSkyBlock.SKY && centerChunk.canSeeSky(mutablePos)) {
            return 15;
        }

        World self = (World) (Object) this;
        IBlockState state = centerChunk.getBlockState(mutablePos);
        int light = lightType == EnumSkyBlock.SKY ? 0 : state.getLightValue(self, mutablePos);
        int opacity = state.getLightOpacity(self, mutablePos);

        if (opacity >= 15 && light > 0) opacity = 1;
        if (opacity < 1) opacity = 1;
        if (opacity >= 15) return 0;
        if (light >= 14) return light;

        for (int[] dir : HYPEROPT_DIRS) {
            int nx = x + dir[0];
            int ny = y + dir[1];
            int nz = z + dir[2];
            if (ny < 0 || ny >= 256) continue;

            mutablePos.setPos(nx, ny, nz);
            Chunk nChunk = hyperopt$getChunkCached(nx >> 4, nz >> 4, chunkCache);
            int neighborLight = nChunk.getLightFor(lightType, mutablePos) - opacity;
            if (neighborLight > light) {
                light = neighborLight;
                if (light >= 14) return light;
            }
        }
        return light;
    }
}
