package com.hyperopt.mixin;

import com.hyperopt.config.HyperOptConfig;
import com.hyperopt.util.SmartAnimationTracker;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BakedQuad.class)
public abstract class MixinBakedQuadSpriteTrack {

    @Shadow @Final protected TextureAtlasSprite sprite;

    @Inject(method = "getVertexData", at = @At("HEAD"))
    private void hyperopt$trackQuadSprite(CallbackInfoReturnable<int[]> cir) {
        if (HyperOptConfig.smartAnimations && this.sprite != null && this.sprite.hasAnimationMetadata()) {
            SmartAnimationTracker.recordSprite(this.sprite);
        }
    }
}
