package net.jahus.strawbedcontrol;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public final class ModConfig {

	private static final File CONFIG_FILE = new File("./config/straw-bed-control.json");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	/** Probability that a straw bed is destroyed after leaving sleep (0: never, 1: always, like Vanilla). */
	public static double breakChance = 1.0;
	public static boolean setSpawnPoint = false;

	private ModConfig() {}

	public static void loadOrCreate() {
		if (CONFIG_FILE.exists()) {
			try (FileReader reader = new FileReader(CONFIG_FILE)) {
				JsonObject json = GSON.fromJson(reader, JsonObject.class);
				boolean needsUpdate = false;

				if (json.has("break_chance")) {
					breakChance = clamp01(json.get("break_chance").getAsDouble());
				} else {
					needsUpdate = true;
				}

				if (json.has("set_spawn_point")) {
					setSpawnPoint = json.get("set_spawn_point").getAsBoolean();
				} else {
					needsUpdate = true;
				}

				if (needsUpdate) {
					save();
					StrawBedControl.LOGGER.info("Updated configuration file with missing values.");
				} else {
					StrawBedControl.LOGGER.info("Loaded configuration from file.");
				}
			} catch (Exception e) {
				StrawBedControl.LOGGER.error("Failed to read config, recreating defaults.", e);
				resetDefaults();
				save();
			}
		} else {
			resetDefaults();
			save();
			StrawBedControl.LOGGER.info("Created default configuration file.");
		}
	}

	private static void resetDefaults() {
		// ToDo: No need to reset defaults
		breakChance = 1.0;
		setSpawnPoint = false;
	}

	private static double clamp01(double v) {
		if (Double.isNaN(v)) return 0.0;
		return Math.clamp(v, 0.0, 1.0);
	}

	private static void save() {
		JsonObject json = new JsonObject();
		json.addProperty("break_chance", breakChance);
		json.addProperty("set_spawn_point", setSpawnPoint);

		CONFIG_FILE.getParentFile().mkdirs();
		try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
			GSON.toJson(json, writer);
		} catch (IOException e) {
			StrawBedControl.LOGGER.error("Failed to write config.", e);
		}
	}
}
