package com.hyperopt.mixin;

import com.hyperopt.config.HyperOptConfig;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MathHelper.class)
public abstract class MixinMathHelper {

    @Unique
    private static final int FAST_SIN_BITS = 12;
    @Unique
    private static final int FAST_SIN_MASK = (1 << FAST_SIN_BITS) - 1;
    @Unique
    private static final float RAD_TO_INDEX = (1 << FAST_SIN_BITS) / (float) (Math.PI * 2.0);
    @Unique
    private static final float[] FAST_SIN_TABLE = new float[1 << FAST_SIN_BITS];

    static {
        for (int i = 0; i < FAST_SIN_TABLE.length; i++) {
            FAST_SIN_TABLE[i] = (float) Math.sin((i + 0.5f) / FAST_SIN_TABLE.length * Math.PI * 2.0);
        }
        FAST_SIN_TABLE[0] = 0.0f;
        FAST_SIN_TABLE[1024] = 1.0f;
        FAST_SIN_TABLE[2048] = 0.0f;
        FAST_SIN_TABLE[3072] = -1.0f;
    }

    @Inject(method = "sin", at = @At("HEAD"), cancellable = true)
    private static void hyperopt$fastSin(float value, CallbackInfoReturnable<Float> cir) {
        if (HyperOptConfig.fastMath) {
            cir.setReturnValue(FAST_SIN_TABLE[(int) (value * RAD_TO_INDEX) & FAST_SIN_MASK]);
        }
    }

    @Inject(method = "cos", at = @At("HEAD"), cancellable = true)
    private static void hyperopt$fastCos(float value, CallbackInfoReturnable<Float> cir) {
        if (HyperOptConfig.fastMath) {
            cir.setReturnValue(FAST_SIN_TABLE[(int) (value * RAD_TO_INDEX + 1024.0f) & FAST_SIN_MASK]);
        }
    }
}
