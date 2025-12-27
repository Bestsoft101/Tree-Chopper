package b100.treechopper.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import b100.treechopper.BlockUtil;
import b100.treechopper.ItemUtil;
import b100.treechopper.TreeChopHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(value = ServerPlayerGameMode.class)
public class ServerPlayerGameModeMixin {
	
	@Shadow
	private ServerLevel level;
	
	@WrapOperation(method = {"incrementDestroyProgress", "handleBlockBreakAction"}, at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/block/state/BlockState;getDestroyProgress(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)F"
	))
	private float modfyBlockBreakSpeed(BlockState state, Player player, BlockGetter blockGetter, BlockPos pos, Operation<Float> original) {
		float delta = original.call(state, player, blockGetter, pos);
		if(BlockUtil.isLog(state) && ItemUtil.isAxe(player.getMainHandItem()) && !player.isCrouching()) {
			delta = TreeChopHelper.modifyBlockBreakSpeed(delta, level, pos, player);
		}
		return delta;
	}
	
}
