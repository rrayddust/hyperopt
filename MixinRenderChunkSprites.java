package com.hyperopt.mixin;

import com.hyperopt.config.HyperOptConfig;
import com.hyperopt.util.ICompiledChunkSprites;
import com.hyperopt.util.SmartAnimationTracker;
import net.minecraft.client.renderer.chunk.ChunkCompileTaskGenerator;
import net.minecraft.client.renderer.chunk.CompiledChunk;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

@Mixin(RenderChunk.class)
public abstract class MixinRenderChunkSprites {

    @Inject(method = "rebuildChunk", at = @At("HEAD"))
    private void hyperopt$beginTrack(float x, float y, float z, ChunkCompileTaskGenerator generator, CallbackInfo ci) {
        if (HyperOptConfig.smartAnimations) {
            SmartAnimationTracker.beginChunkBuild();
        }
    }

    @Inject(method = "rebuildChunk", at = @At("RETURN"))
    private void hyperopt$endTrack(float x, float y, float z, ChunkCompileTaskGenerator generator, CallbackInfo ci) {
        if (HyperOptConfig.smartAnimations) {
            Set<TextureAtlasSprite> sprites = SmartAnimationTracker.endChunkBuild();
            CompiledChunk compiled = generator.getCompiledChunk();
            if (compiled != null && compiled != CompiledChunk.DUMMY) {
                ((ICompiledChunkSprites) compiled).hyperopt$setVisibleSprites(sprites);
            }
        }
    }
}
