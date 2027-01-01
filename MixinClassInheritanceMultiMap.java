package com.hyperopt.mixin;

import net.minecraft.util.ClassInheritanceMultiMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collections;
import java.util.List;

@Mixin(ClassInheritanceMultiMap.class)
public abstract class MixinClassInheritanceMultiMap<T> {

    @Shadow @Final private List<T> values;

    @Inject(method = "getByClass", at = @At("HEAD"), cancellable = true)
    private <S> void hyperopt$fastEmptyLookup(Class<S> clazz, CallbackInfoReturnable<Iterable<S>> cir) {
        if (this.values.isEmpty()) {
            cir.setReturnValue(Collections.emptyList());
        }
    }
}
