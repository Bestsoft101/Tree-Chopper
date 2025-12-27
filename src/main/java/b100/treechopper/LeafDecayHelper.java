package b100.treechopper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

public class LeafDecayHelper {
	
	public static final int LEAF_DECAY_DISTANCE = 7;
	
	public static void onNeighborUpdate(Level world, BlockState state, BlockPos pos, Block changedBlock, BlockPos changedPos) {
		if(world.isClientSide) {
			return;
		}
		
		if(BlockUtil.isLeaf(state) && !state.getValue(LeavesBlock.PERSISTENT)) {
			BlockState changedTo = world.getBlockState(changedPos);
			
			if((BlockUtil.isLogOrLeaf(changedBlock)) && changedTo.isAir()) {
				int distance = getDistanceToNearestLog(world, pos);
				if(distance >= LEAF_DECAY_DISTANCE) {
					world.setBlock(pos, state.setValue(LeavesBlock.DISTANCE, 7), Block.UPDATE_NONE);
					world.scheduleTick(pos, state.getBlock(), getRandomDecayDelay(world.random));
					return;
				}
				
				if(state.getValue(LeavesBlock.DISTANCE) != distance) {
					state = state.setValue(LeavesBlock.DISTANCE, distance);
					world.setBlock(pos, state, Block.UPDATE_NONE);
					
					for(int i=0; i < LEAF_SEARCH_OFFSETS.length; i++) {
						BlockPos neighborPos = pos.offset(LEAF_SEARCH_OFFSETS[i]);
						if(BlockUtil.isLeaf(world.getBlockState(neighborPos))) {
							world.scheduleTick(neighborPos, state.getBlock(), 1);
						}
					}
				}
			}
		}
	}
	
	public static boolean onTickLeaves(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
		if(state.getValue(LeavesBlock.PERSISTENT)) {
			return true;
		}
		
		int distance = state.getValue(LeavesBlock.DISTANCE);
		if(distance >= LEAF_DECAY_DISTANCE) {
			decay(world, pos, state);
			return true;
		}
		
		int actualDistance = getDistanceToNearestLog(world, pos);
		if(actualDistance >= LEAF_DECAY_DISTANCE) {
			world.setBlock(pos, state.setValue(LeavesBlock.DISTANCE, 7), Block.UPDATE_NONE);
			world.scheduleTick(pos, state.getBlock(), getRandomDecayDelay(random));
			return true;
		}
		
		if(distance != actualDistance) {
			state = state.setValue(LeavesBlock.DISTANCE, actualDistance);
			world.setBlock(pos, state, Block.UPDATE_NONE);
			
			for(int i=0; i < LEAF_SEARCH_OFFSETS.length; i++) {
				BlockPos neighborPos = pos.offset(LEAF_SEARCH_OFFSETS[i]);
				if(BlockUtil.isLeaf(world.getBlockState(neighborPos))) {
					world.scheduleTick(neighborPos, state.getBlock(), 1);
				}
			}
		}
		return true;
	}
	
	public static boolean decay(Level world, BlockPos pos, BlockState state) {
		if(world.removeBlock(pos, false)) {
			Block.dropResources(state, world, pos);
			return true;
		}
		return false;
	}
	
	public static int getRandomDecayDelay(RandomSource random) {
		return 1 + random.nextInt(10);
	}
	
	public static int getDistanceToNearestLog(Level world, BlockPos startPosition) {
		final int attempts = LEAF_DECAY_DISTANCE - 1;
		
		Set<BlockPos> allSet = new HashSet<>();
		allSet.add(startPosition);

		List<BlockPos> foundLastAttempt = new ArrayList<>();
		foundLastAttempt.add(startPosition);
		
		Set<BlockPos> foundThisAttempt = new HashSet<>();
		
		for(int attempt = 0; attempt < attempts; attempt++) {
			foundThisAttempt.clear();
			
			for(int i=0; i < foundLastAttempt.size(); i++) {
				BlockPos pos = foundLastAttempt.get(i);
				
				for(int j=0; j < LEAF_SEARCH_OFFSETS.length; j++) {
					BlockPos pos1 = pos.offset(LEAF_SEARCH_OFFSETS[j]);
					if(allSet.contains(pos1)) {
						continue;
					}
					
					BlockState state = world.getBlockState(pos1);
					if(BlockUtil.isLog(state)) {
						return attempt + 1;
					}
					if(BlockUtil.isLeaf(state)) {
						foundThisAttempt.add(pos1);
					}
				}
			}
			
			if(foundThisAttempt.size() == 0) {
				break;
			}
			
			foundLastAttempt.clear();
			
			foundLastAttempt.addAll(foundThisAttempt);
			allSet.addAll(foundThisAttempt);
			
			foundThisAttempt.clear();
		}
		
		return attempts + 7;
	}
	
	private static final BlockPos[] LEAF_SEARCH_OFFSETS = new BlockPos[] {
		new BlockPos( 0,  0, -1),
		new BlockPos( 0,  0,  1),
		new BlockPos( 0, -1,  0),
		new BlockPos( 0,  1,  0),
		new BlockPos(-1,  0,  0),
		new BlockPos( 1,  0,  0)
	};
}
