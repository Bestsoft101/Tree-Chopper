package b100.treechopper.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import b100.treechopper.LeafDecayHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(value = LeavesBlock.class)
public class LeavesBlockMixin {
	
	@Inject(method = "updateShape", at = @At("HEAD"), cancellable = true)
	private void onUpdateLeaves(BlockState state, Direction direction, BlockState state2, LevelAccessor levelAccessor, BlockPos pos, BlockPos pos2, CallbackInfoReturnable<BlockState> ci) {
		ci.setReturnValue(state);	
	}
	
	@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
	private void onTick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random, CallbackInfo ci) {
		if(LeafDecayHelper.onTickLeaves(state, world, pos, random)) {
			ci.cancel();	
		}
	}
	
}
