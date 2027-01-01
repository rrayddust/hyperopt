package com.hyperopt.mixin;

import com.hyperopt.config.HyperOptConfig;
import com.hyperopt.util.ICompiledChunkSprites;
import com.hyperopt.util.ISmartSprite;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ChunkRenderContainer;
import net.minecraft.client.renderer.chunk.CompiledChunk;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

@Mixin(ChunkRenderContainer.class)
public abstract class MixinChunkRenderContainer {

    @Inject(method = "addRenderChunk", at = @At("HEAD"), cancellable = true)
    private void hyperopt$sphericalCullAndMarkSprites(RenderChunk renderChunkIn, BlockRenderLayer layer, CallbackInfo ci) {
        if (HyperOptConfig.sphericalChunkCulling) {
            Minecraft mc = Minecraft.getMinecraft();
            Entity viewer = mc.getRenderViewEntity();
            if (viewer != null) {
                BlockPos pos = renderChunkIn.getPosition();
                double dx = (pos.getX() + 8.0) - viewer.posX;
                double dz = (pos.getZ() + 8.0) - viewer.posZ;
                double maxDist = (mc.gameSettings.renderDistanceChunks * 16.0) + 24.0;
                if (dx * dx + dz * dz > maxDist * maxDist) {
                    ci.cancel();
                    return;
                }
            }
        }

        if (HyperOptConfig.smartAnimations) {
            CompiledChunk compiled = renderChunkIn.getCompiledChunk();
            if (compiled != null && compiled != CompiledChunk.DUMMY) {
                Set<TextureAtlasSprite> sprites = ((ICompiledChunkSprites) compiled).hyperopt$getVisibleSprites();
                if (sprites != null) {
                    for (TextureAtlasSprite sprite : sprites) {
                        ((ISmartSprite) sprite).hyperopt$markActive();
                    }
                }
            }
        }
    }
}
