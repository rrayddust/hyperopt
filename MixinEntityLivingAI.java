package com.hyperopt.mixin;

import com.hyperopt.config.HyperOptConfig;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityLiving.class)
public abstract class MixinEntityLivingAI extends EntityLivingBase {

    protected MixinEntityLivingAI(World worldIn) {
        super(worldIn);
    }

    @Inject(method = "updateEntityActionState", at = @At("HEAD"), cancellable = true)
    private void hyperopt$throttleDistantAI(CallbackInfo ci) {
        if (!HyperOptConfig.throttleDistantAI || this.world.isRemote) return;
        if (!this.isNonBoss() || this.hurtTime > 0 || this.isBurning()) return;

        if ((this.ticksExisted % HyperOptConfig.distantAiTickInterval) != 0) {
            if (this.world.getClosestPlayerToEntity(this, HyperOptConfig.aiFullTickDistance) == null) {
                ci.cancel();
            }
        }
    }
}
