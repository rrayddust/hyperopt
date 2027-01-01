package com.hyperopt.mixin;

import com.hyperopt.config.HyperOptConfig;
import net.minecraft.block.BlockLeavesBase;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockLeavesBase.class)
public abstract class MixinBlockLeavesCull {

    @Inject(method = "shouldSideBeRendered", at = @At("HEAD"), cancellable = true)
    private void hyperopt$cullAdjacentLeaves(
        IBlockState blockState,
        IBlockAccess blockAccess,
        BlockPos pos,
        EnumFacing side,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (!HyperOptConfig.cullLeaves) return;

        IBlockState neighbor = blockAccess.getBlockState(pos.offset(side));
        if (neighbor.getBlock() instanceof BlockLeavesBase) {
            cir.setReturnValue(false);
        }
    }
}
