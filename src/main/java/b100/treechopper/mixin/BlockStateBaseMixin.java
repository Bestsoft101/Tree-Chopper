package b100.treechopper.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import b100.treechopper.LeafDecayHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(value = BlockStateBase.class)
public class BlockStateBaseMixin {
	
	@Inject(method = "handleNeighborChanged", at = @At(value = "TAIL"))
	private void onHandleNeighborChanged(Level world, BlockPos pos, Block block, BlockPos pos2, boolean bl, CallbackInfo ci) {
		BlockState state = (BlockState)(Object)this;
		LeafDecayHelper.onNeighborUpdate(world, state, pos, block, pos2);
	}
	
}
