package com.hyperopt.mixin;

import com.hyperopt.config.HyperOptConfig;
import net.minecraft.client.renderer.chunk.ChunkRenderDispatcher;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ChunkRenderDispatcher.class)
public abstract class MixinChunkRenderDispatcher {

    @ModifyVariable(method = "<init>(I)V", at = @At("HEAD"), argsOnly = true)
    private static int hyperopt$boostBuilderThreads(int countRenderBuilders) {
        if (HyperOptConfig.boostChunkBuilderThreads && countRenderBuilders < 0) {
            int cores = Runtime.getRuntime().availableProcessors();
            return MathHelper.clamp(cores - 2, 2, 6);
        }
        return countRenderBuilders;
    }
}
