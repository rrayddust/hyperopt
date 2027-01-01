package com.hyperopt.mixin;

import com.hyperopt.config.HyperOptConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayDeque;

@Mixin(ParticleManager.class)
public abstract class MixinParticleCulling {

    @Shadow @Final private ArrayDeque<Particle>[][] fxLayers;

    @Inject(method = "addEffect", at = @At("HEAD"), cancellable = true)
    private void hyperopt$cullParticles(Particle effect, CallbackInfo ci) {
        if (!HyperOptConfig.particleCulling || effect == null) return;

        Entity viewer = Minecraft.getMinecraft().getRenderViewEntity();
        if (viewer != null) {
            AccessorParticle acc = (AccessorParticle) effect;
            double dx = acc.hyperopt$getPosX() - viewer.posX;
            double dy = acc.hyperopt$getPosY() - viewer.posY;
            double dz = acc.hyperopt$getPosZ() - viewer.posZ;
            double maxDist = HyperOptConfig.maxParticleDistance;

            if (dx * dx + dy * dy + dz * dz > maxDist * maxDist) {
                ci.cancel();
                return;
            }
        }

        int total = 0;
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 2; j++) {
                total += this.fxLayers[i][j].size();
                if (total >= HyperOptConfig.maxParticles) {
                    ci.cancel();
                    return;
                }
            }
        }
    }
}
