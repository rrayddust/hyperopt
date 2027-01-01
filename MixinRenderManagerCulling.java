package com.hyperopt.mixin;

import com.hyperopt.config.HyperOptConfig;
import com.hyperopt.util.OcclusionCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderManager.class)
public abstract class MixinRenderManagerCulling {

    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void hyperopt$cullEntities(
        Entity entityIn,
        ICamera camera,
        double camX,
        double camY,
        double camZ,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (!HyperOptConfig.entityCulling) return;

        if (entityIn == Minecraft.getMinecraft().getRenderViewEntity()
            || entityIn instanceof EntityPlayer
            || entityIn instanceof EntityDragon
            || entityIn instanceof EntityWither
            || entityIn.ignoreFrustumCheck
            || entityIn.isGlowing()) {
            return;
        }

        double maxDist = HyperOptConfig.maxEntityRenderDistance;
        double distSq = entityIn.getDistanceSq(camX, camY, camZ);
        if (distSq > maxDist * maxDist) {
            cir.setReturnValue(false);
            return;
        }

        if (distSq > 36.0 && OcclusionCache.isEntityOccluded(entityIn, camX, camY, camZ)) {
            cir.setReturnValue(false);
        }
    }
}
