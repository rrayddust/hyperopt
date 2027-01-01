package com.hyperopt.mixin;

import net.minecraft.client.renderer.block.model.BakedQuad;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BakedQuad.class)
public interface AccessorBakedQuad {
    @Accessor("vertexData") int[] hyperopt$getVertexData();
    @Mutable @Accessor("vertexData") void hyperopt$setVertexData(int[] data);
}
