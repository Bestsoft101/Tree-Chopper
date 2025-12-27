package b100.treechopper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class TreeChopHelper {
	
	public final ServerLevel world;
	public final Player player;
	public final BlockPos basePosition;
	
	public TreeChopHelper(ServerLevel world, Player player, BlockPos pos) {
		this.world = world;
		this.player = player;
		this.basePosition = pos;
	}
	
	public boolean chopTree() {
		final ItemStack item = player.getMainHandItem();
		List<BlockPos> allLogs = getAllConnectedLogs(basePosition, 1024);
		breakLogs(allLogs, item);
		return true;
	}
	
	public List<BlockPos> getAllConnectedLogs(BlockPos startPosition, final int attempts) {
		List<BlockPos> allList = new ArrayList<>();
		allList.add(startPosition);
		
		Set<BlockPos> allSet = new HashSet<>();
		allSet.add(startPosition);

		List<BlockPos> foundLastAttempt = new ArrayList<>();
		foundLastAttempt.add(startPosition);
		
		Set<BlockPos> foundThisAttempt = new HashSet<>();
		
		for(int attempt = 0; attempt < attempts; attempt++) {
			foundThisAttempt.clear();
			
			for(int i=0; i < foundLastAttempt.size(); i++) {
				BlockPos pos = foundLastAttempt.get(i);
				
				for(int j=0; j < LOG_SEARCH_OFFSETS.length; j++) {
					BlockPos pos1 = pos.offset(LOG_SEARCH_OFFSETS[j]);
					if(allSet.contains(pos1)) {
						continue;
					}
					
					if(BlockUtil.isLog(world.getBlockState(pos1))) {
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
			allList.addAll(foundThisAttempt);
			
			foundThisAttempt.clear();
		}
		
		return allList;
	}
	
	public void breakLogs(List<BlockPos> allLogs, ItemStack item) {
		for(int i = allLogs.size() - 1; i >= 0; i--) {
			BlockPos pos = allLogs.get(i);
			
			BlockState state = world.getBlockState(pos);
			
			if(world.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL)) {
				world.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(state));
				if(!player.isCreative()) {
					state.getBlock().playerDestroy(world, player, pos, state, null, item);
					item.hurtAndBreak(1, player, player.getEquipmentSlotForItem(item));
					
					if(player.getMainHandItem().isEmpty()) {
						break;
					}
				}
			}
		}
	}
	
	////////////////////////////////
	
	private static final BlockPos[] LOG_SEARCH_OFFSETS = new BlockPos[17];
	static {
		int i=0;
		for(int x = -1; x <= 1; x++) {
			for(int y = 0; y <= 1; y++) {
				for(int z = -1; z <= 1; z++) {
					if(x == 0 && y == 0 && z == 0) {
						continue;
					}
					LOG_SEARCH_OFFSETS[i++] = new BlockPos(x, y, z);
				}
			}
		}
	}
	
	public static boolean beforePlayerBlockBreak(Level world, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity) {
		if(canChopTree(state, player)) {
			ServerLevel serverWorld = (ServerLevel) world;
			if(new TreeChopHelper(serverWorld, player, pos).chopTree()) {
				return false;
			}
		}
		return true;
	}
	
	public static boolean canChopTree(BlockState state, Player player) {
		if(!player.isCrouching()) {
			if(BlockUtil.isLog(state)) {
				if(ItemUtil.isAxe(player.getMainHandItem())) {
					return true;
				}
			}	
		}
		return false;
	}
	
	public static int countConnectedLogs(Level world, BlockPos startPosition, final int attempts, final int maxBlocks) {
		Set<BlockPos> allSet = new HashSet<>();
		allSet.add(startPosition);

		List<BlockPos> foundLastAttempt = new ArrayList<>();
		foundLastAttempt.add(startPosition);
		
		Set<BlockPos> foundThisAttempt = new HashSet<>();
		
		for(int attempt = 0; attempt < attempts; attempt++) {
			foundThisAttempt.clear();
			
			for(int i=0; i < foundLastAttempt.size(); i++) {
				BlockPos pos = foundLastAttempt.get(i);
				
				for(int j=0; j < LOG_SEARCH_OFFSETS.length; j++) {
					BlockPos pos1 = pos.offset(LOG_SEARCH_OFFSETS[j]);
					if(allSet.contains(pos1)) {
						continue;
					}
					
					if(BlockUtil.isLog(world.getBlockState(pos1))) {
						foundThisAttempt.add(pos1);
						
						if(allSet.size() + foundThisAttempt.size() >= maxBlocks) {
							break;
						}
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
			
			if(allSet.size() >= maxBlocks) {
				break;
			}
		}
		
		return allSet.size();
	}
	
	public static float modifyBlockBreakSpeed(float delta, Level world, BlockPos pos, Player player) {
		// Up to 64 connected blocks affect the block break speed
		int connectedLogs = TreeChopHelper.countConnectedLogs(world, pos, 32, 64) - 1;
		
		// Blocks that don't get broken because the tool doesn't have enough durability won't affect break time
		ItemStack item = player.getMainHandItem();
		int durability = item.getMaxDamage() - item.getDamageValue() - 1;
		if(durability < connectedLogs) {
			connectedLogs = durability;
		}
		
		// Connected blocks only affect the block break time by 50%
		float connectedBlockBreakTimeMultiplier = 0.5f;
		
		delta *= 1.0f / (1.0f + connectedLogs * connectedBlockBreakTimeMultiplier);
		return delta;
	}
	
}
