package net.jahus.strawbedcontrol;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(StrawBedControl.MOD_ID)
public class StrawBedControl {
	public static final String MOD_ID = "strawbedcontrol";
	public static final Logger LOGGER = LoggerFactory.getLogger("StrawBedControl");

	public StrawBedControl(IEventBus modBus) {
		ModConfig.loadOrCreate();
		LOGGER.info(
				"Straw Bed Control started (break_chance={}, set_spawn_point={})",
				ModConfig.breakChance, ModConfig.setSpawnPoint
		);
	}
}
