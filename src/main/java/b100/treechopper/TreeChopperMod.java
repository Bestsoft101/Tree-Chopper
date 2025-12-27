package b100.treechopper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;

public class TreeChopperMod implements ModInitializer {
	
	public static final String MODID = "treechopper";
	public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

	@Override
	public void onInitialize() {
		PlayerBlockBreakEvents.BEFORE.register(TreeChopHelper::beforePlayerBlockBreak);
	}
}