package com.hyperopt.mixin;

import com.hyperopt.config.HyperOptConfig;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ResourceLocation.class)
public abstract class MixinResourceLocation {

    @Shadow @Mutable @Final protected String namespace;
    @Shadow @Mutable @Final protected String path;

    @Inject(method = "<init>(I[Ljava/lang/String;)V", at = @At("RETURN"))
    private void hyperopt$internStrings(int unused, String[] resourceName, CallbackInfo ci) {
        if (HyperOptConfig.internResourceLocations) {
            if (this.namespace != null) {
                this.namespace = this.namespace.intern();
            }
            if (this.path != null) {
                this.path = this.path.intern();
            }
        }
    }
}
