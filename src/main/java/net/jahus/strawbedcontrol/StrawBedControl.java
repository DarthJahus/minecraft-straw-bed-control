package net.jahus.strawbedcontrol;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class StrawBedControl implements ModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("StrawBedControl");

	@Override
	public void onInitialize() {
		ModConfig.loadOrCreate();
		LOGGER.info(
				"Straw Bed Control started (break_chance={}, set_spawn_point={})",
				ModConfig.breakChance, ModConfig.setSpawnPoint
		);
	}
}
