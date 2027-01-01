package com.hyperopt.mixin;

import com.hyperopt.config.HyperOptConfig;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.settings.GameSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameSettings.class)
public abstract class MixinGameSettingsVBO {

    @Shadow public boolean useVbo;

    @Inject(method = "loadOptions", at = @At("RETURN"))
    private void hyperopt$forceEnableVbo(CallbackInfo ci) {
        if (HyperOptConfig.forceVbo && OpenGlHelper.vboSupported) {
            this.useVbo = true;
        }
    }
}
