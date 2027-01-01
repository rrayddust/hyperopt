package com.hyperopt.mixin;

import com.hyperopt.config.HyperOptConfig;
import com.hyperopt.util.ISmartSprite;
import com.hyperopt.util.SmartAnimationTracker;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TextureAtlasSprite.class)
public abstract class MixinTextureAtlasSprite implements ISmartSprite {

    @Shadow public abstract boolean hasAnimationMetadata();

    @Unique
    private volatile boolean hyperopt$active = true;

    @Override
    public void hyperopt$markActive() {
        this.hyperopt$active = true;
    }

    @Override
    public boolean hyperopt$consumeActive() {
        boolean wasActive = this.hyperopt$active;
        this.hyperopt$active = false;
        return wasActive;
    }

    @Inject(method = "getInterpolatedU", at = @At("HEAD"))
    private void hyperopt$onFluidOrDynamicU(double u, CallbackInfoReturnable<Float> cir) {
        if (HyperOptConfig.smartAnimations && this.hasAnimationMetadata()) {
            SmartAnimationTracker.recordSprite((TextureAtlasSprite) (Object) this);
        }
    }
}
