package b100.treechopper;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

public abstract class BlockUtil {
	
	public static boolean isLog(BlockState state) {
		return state.is(BlockTags.LOGS);
	}
	
	public static boolean isLeaf(BlockState state) {
		return state.getBlock() instanceof LeavesBlock;
	}
	
	public static boolean isLog(Block block) {
		return isLog(block.defaultBlockState());
	}
	
	public static boolean isLeaf(Block block) {
		return isLeaf(block.defaultBlockState());
	}
	
	public static boolean isLogOrLeaf(Block block) {
		return isLog(block) || isLeaf(block);
	}
	
}
