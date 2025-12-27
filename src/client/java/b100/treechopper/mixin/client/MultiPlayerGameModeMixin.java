package b100.treechopper.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import b100.treechopper.BlockUtil;
import b100.treechopper.ItemUtil;
import b100.treechopper.TreeChopHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(value = MultiPlayerGameMode.class)
public class MultiPlayerGameModeMixin {

	@Shadow
	private Minecraft minecraft;
	
	@WrapOperation(method = "continueDestroyBlock", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/block/state/BlockState;getDestroyProgress(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)F"
	))
	private float modfyBlockBreakSpeed(BlockState state, Player player, BlockGetter blockGetter, BlockPos pos, Operation<Float> original) {
		float delta = original.call(state, player, blockGetter, pos);
		if(BlockUtil.isLog(state) && ItemUtil.isAxe(player.getMainHandItem()) && !player.isCrouching()) {
			delta = TreeChopHelper.modifyBlockBreakSpeed(delta, minecraft.level, pos, player);
		}
		return delta;
	}
	
	@Inject(method = "destroyBlock", at = @At(value = "HEAD"), cancellable = true)
	private void cancelBlockDestroy(BlockPos pos, CallbackInfoReturnable<Boolean> ci) {
		BlockState state = minecraft.level.getBlockState(pos);
		Player player = minecraft.player;
		
		if(TreeChopHelper.canChopTree(state, player)) {
			ci.setReturnValue(false);
		}
	}
	
}
