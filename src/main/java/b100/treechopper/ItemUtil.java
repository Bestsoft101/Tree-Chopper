package b100.treechopper;

import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public abstract class ItemUtil {
	
	public static boolean isAxe(Item item) {
		return item instanceof AxeItem;
	}
	
	public static boolean isAxe(ItemStack stack) {
		return isAxe(stack.getItem());
	}
	
}
