package com.hyperopt.mixin;

import com.hyperopt.config.HyperOptConfig;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MixinMinecraftDynamicFPS {

    @Inject(method = "getLimitFramerate", at = @At("HEAD"), cancellable = true)
    private void hyperopt$limitUnfocusedFps(CallbackInfoReturnable<Integer> cir) {
        if (HyperOptConfig.dynamicFps && !Display.isActive()) {
            cir.setReturnValue(HyperOptConfig.unfocusedFps);
        }
    }

    @Inject(method = "isFramerateLimitBelowMax", at = @At("HEAD"), cancellable = true)
    private void hyperopt$forceLimitWhenUnfocused(CallbackInfoReturnable<Boolean> cir) {
        if (HyperOptConfig.dynamicFps && !Display.isActive()) {
            cir.setReturnValue(true);
        }
    }
}
