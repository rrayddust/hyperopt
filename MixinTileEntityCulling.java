package com.hyperopt.mixin;

import com.hyperopt.config.HyperOptConfig;
import com.hyperopt.util.OcclusionCache;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.tileentity.TileEntityEndGateway;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TileEntityRendererDispatcher.class)
public abstract class MixinTileEntityCulling {

    @Shadow public World world;
    @Shadow public double entityX;
    @Shadow public double entityY;
    @Shadow public double entityZ;

    @Inject(method = "render(Lnet/minecraft/tileentity/TileEntity;FI)V", at = @At("HEAD"), cancellable = true)
    private void hyperopt$cullTileEntities(TileEntity tileEntityIn, float partialTicks, int destroyStage, CallbackInfo ci) {
        if (!HyperOptConfig.tileEntityCulling || tileEntityIn == null) return;
        if (tileEntityIn instanceof TileEntityBeacon || tileEntityIn instanceof TileEntityEndGateway) return;

        double maxDist = HyperOptConfig.maxTileEntityRenderDistance;
        double distSq = tileEntityIn.getDistanceSq(this.entityX, this.entityY, this.entityZ);
        if (distSq > maxDist * maxDist) {
            ci.cancel();
            return;
        }

        if (distSq > 64.0 && OcclusionCache.isBlockPosOccluded(this.world, tileEntityIn.getPos(), this.entityX, this.entityY, this.entityZ)) {
            ci.cancel();
        }
    }
}
