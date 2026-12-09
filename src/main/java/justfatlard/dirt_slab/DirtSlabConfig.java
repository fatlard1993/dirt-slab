package justfatlard.dirt_slab;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

public class DirtSlabConfig {
	private static final Logger LOGGER = LoggerFactory.getLogger(DirtSlab.MOD_ID);
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("dirt-slab.json");

	/**
	 * Which defaults a saved file has already been offered. Version 1 is the original set (files
	 * written before this key existed); each later version adds the pairs listed for it in
	 * {@link #addedInVersion}. A file is offered each newer pair once and then marked current, so a
	 * pair the player deletes stays deleted.
	 */
	static final int DEFAULTS_VERSION = 2;

	public boolean worldgenEnabled = true;
	public final Map<String, String> terrainSlabs = new LinkedHashMap<>();
	private final Path path;

	private DirtSlabConfig(Path path) {
		this.path = path;
	}

	public static DirtSlabConfig load() {
		return load(CONFIG_PATH);
	}

	/** Reads one config file; public for the gametest, which hands it a scratch file. */
	public static DirtSlabConfig load(Path configPath) {
		DirtSlabConfig config = new DirtSlabConfig(configPath);
		config.populateDefaults();

		if (Files.exists(configPath)) {
			try (Reader reader = Files.newBufferedReader(configPath)) {
				JsonObject json = GSON.fromJson(reader, JsonObject.class);

				if (json.has("worldgen_enabled")) {
					config.worldgenEnabled = json.get("worldgen_enabled").getAsBoolean();
				}

				if (json.has("terrain_slabs")) {
					config.terrainSlabs.clear();
					JsonObject slabs = json.getAsJsonObject("terrain_slabs");
					for (Map.Entry<String, JsonElement> entry : slabs.entrySet()) {
						config.terrainSlabs.put(entry.getKey(), entry.getValue().getAsString());
					}
				}

				int seen = json.has("defaults_version") ? json.get("defaults_version").getAsInt() : 1;
				if (seen < DEFAULTS_VERSION) {
					for (int version = seen + 1; version <= DEFAULTS_VERSION; version++) {
						addedInVersion(version).forEach(config.terrainSlabs::putIfAbsent);
					}
					config.save();
					LOGGER.info("Added the terrain slabs new since this config was written to {}", configPath);
				}

				LOGGER.info("Loaded config from {}", configPath);
			} catch (Exception e) {
				LOGGER.error("Failed to load config, using defaults", e);
				config = new DirtSlabConfig(configPath);
				config.populateDefaults();
			}
		} else {
			config.save();
			LOGGER.info("Created default config at {}", configPath);
		}

		return config;
	}

	/** Saved at once; the terrain only reads it at start, so it takes effect after a restart. */
	public void setWorldgenEnabled(boolean enabled) {
		worldgenEnabled = enabled;
		save();
	}

	private void save() {
		try {
			JsonObject json = new JsonObject();
			json.add("worldgen_enabled", new JsonPrimitive(worldgenEnabled));
			json.add("defaults_version", new JsonPrimitive(DEFAULTS_VERSION));

			JsonObject slabs = new JsonObject();
			for (Map.Entry<String, String> entry : terrainSlabs.entrySet()) {
				slabs.addProperty(entry.getKey(), entry.getValue());
			}
			json.add("terrain_slabs", slabs);

			Files.createDirectories(path.getParent());
			// Written beside the real file and moved over it whole: opening the real file to write
			// empties it first, and a game stopped mid-write leaves a torn file read back as defaults.
			Path tmp = path.resolveSibling(path.getFileName() + ".tmp");
			Files.writeString(tmp, GSON.toJson(json));
			try {
				Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException e) {
			LOGGER.error("Failed to save config", e);
		}
	}

	public Map<Block, Block> resolveTerrainSlabs() {
		Map<Block, Block> resolved = new LinkedHashMap<>();

		for (Map.Entry<String, String> entry : terrainSlabs.entrySet()) {
			Identifier sourceId = Identifier.parse(entry.getKey());
			Identifier targetId = Identifier.parse(entry.getValue());

			if (!BuiltInRegistries.BLOCK.containsKey(sourceId) || !BuiltInRegistries.BLOCK.containsKey(targetId)) {
				LOGGER.warn("Skipping terrain slab mapping: {} -> {} (block not found)", entry.getKey(), entry.getValue());
				continue;
			}

			resolved.put(BuiltInRegistries.BLOCK.getValue(sourceId), BuiltInRegistries.BLOCK.getValue(targetId));
		}

		return resolved;
	}

	private void populateDefaults() {
		// Dirt types → mod slabs
		terrainSlabs.put("minecraft:grass_block", "dirt-slab-justfatlard:grass_slab");
		terrainSlabs.put("minecraft:dirt", "dirt-slab-justfatlard:dirt_slab");
		terrainSlabs.put("minecraft:coarse_dirt", "dirt-slab-justfatlard:coarse_dirt_slab");
		terrainSlabs.put("minecraft:podzol", "dirt-slab-justfatlard:podzol_slab");
		terrainSlabs.put("minecraft:mycelium", "dirt-slab-justfatlard:mycelium_slab");
		terrainSlabs.put("minecraft:mud", "dirt-slab-justfatlard:mud_slab");
		terrainSlabs.put("minecraft:rooted_dirt", "dirt-slab-justfatlard:rooted_dirt_slab");
		terrainSlabs.put("minecraft:dirt_path", "dirt-slab-justfatlard:grass_path_slab");

		// Stone types → vanilla slabs
		terrainSlabs.put("minecraft:stone", "minecraft:stone_slab");
		terrainSlabs.put("minecraft:deepslate", "minecraft:deepslate_tile_slab");
		terrainSlabs.put("minecraft:tuff", "minecraft:tuff_slab");
		terrainSlabs.put("minecraft:andesite", "minecraft:andesite_slab");
		terrainSlabs.put("minecraft:diorite", "minecraft:diorite_slab");
		terrainSlabs.put("minecraft:granite", "minecraft:granite_slab");
		for (int version = 2; version <= DEFAULTS_VERSION; version++) {
			terrainSlabs.putAll(addedInVersion(version));
		}

		// Sandstone types → vanilla slabs
		terrainSlabs.put("minecraft:sandstone", "minecraft:sandstone_slab");
		terrainSlabs.put("minecraft:smooth_sandstone", "minecraft:smooth_sandstone_slab");
		terrainSlabs.put("minecraft:red_sandstone", "minecraft:red_sandstone_slab");
		terrainSlabs.put("minecraft:smooth_red_sandstone", "minecraft:smooth_red_sandstone_slab");
	}

	/** The default pairs a version added after the original set. */
	private static Map<String, String> addedInVersion(int version) {
		Map<String, String> added = new LinkedHashMap<>();
		switch (version) {
			// 26.4's calcite slab, for the calcite of mountain peaks
			case 2 -> added.put("minecraft:calcite", "minecraft:calcite_slab");
			default -> { }
		}
		return added;
	}
}
