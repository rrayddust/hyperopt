package com.hyperopt.util;

import com.hyperopt.HyperOptMod;
import com.hyperopt.config.HyperOptConfig;
import com.hyperopt.mixin.AccessorBakedQuad;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.registry.IRegistry;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mod.EventBusSubscriber(modid = HyperOptMod.MODID, value = Side.CLIENT)
public final class ModelDeduplicator {

    private static final Logger LOGGER = LogManager.getLogger(HyperOptMod.NAME);

    private static final class IntArrayKey {
        final int[] data;
        final int hash;

        IntArrayKey(int[] data) {
            this.data = data;
            this.hash = Arrays.hashCode(data);
        }

        @Override
        public int hashCode() {
            return this.hash;
        }

        @Override
        public boolean equals(Object obj) {
            return this == obj || (obj instanceof IntArrayKey && Arrays.equals(this.data, ((IntArrayKey) obj).data));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onModelBake(ModelBakeEvent event) {
        if (!HyperOptConfig.deduplicateModels) return;

        IRegistry<ModelResourceLocation, IBakedModel> registry = event.getModelRegistry();
        Map<IntArrayKey, int[]> cache = new HashMap<>(16384);
        int deduplicatedCount = 0;

        for (IBakedModel model : registry) {
            if (model == null) continue;

            deduplicatedCount += deduplicateSide(model, null, cache);
            for (EnumFacing side : EnumFacing.VALUES) {
                deduplicatedCount += deduplicateSide(model, side, cache);
            }
        }

        long bytesSaved = deduplicatedCount * 128L;
        LOGGER.info("[HyperOpt] Model deduplication finished: merged {} duplicate BakedQuad vertex arrays (~{} MB RAM saved).",
            deduplicatedCount, bytesSaved / (1024 * 1024));
    }

    private static int deduplicateSide(IBakedModel model, EnumFacing side, Map<IntArrayKey, int[]> cache) {
        int merged = 0;
        try {
            List<BakedQuad> quads = model.getQuads(null, side, 0L);
            if (quads == null || quads.isEmpty()) return 0;

            for (BakedQuad quad : quads) {
                if (quad == null) continue;
                AccessorBakedQuad acc = (AccessorBakedQuad) quad;
                int[] data = acc.hyperopt$getVertexData();
                if (data == null || data.length == 0) continue;

                IntArrayKey key = new IntArrayKey(data);
                int[] existing = cache.get(key);
                if (existing != null) {
                    if (existing != data) {
                        acc.hyperopt$setVertexData(existing);
                        merged++;
                    }
                } else {
                    cache.put(key, data);
                }
            }
        } catch (Throwable ignored) {
            // Dynamic modded models may require a non-null IBlockState; safely skip.
        }
        return merged;
    }
}
