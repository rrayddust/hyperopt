package com.hyperopt.mixin;

import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Particle.class)
public interface AccessorParticle {
    @Accessor("posX") double hyperopt$getPosX();
    @Accessor("posY") double hyperopt$getPosY();
    @Accessor("posZ") double hyperopt$getPosZ();
}
