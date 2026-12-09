package justfatlard.dirt_slab.gametest;

import java.nio.file.Files;
import java.nio.file.Path;
import justfatlard.dirt_slab.DirtSlabConfig;
import justfatlard.dirt_slab.SlabRegistry;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.world.level.block.Blocks;

/**
 * Calcite edges in new terrain turn to calcite slabs, including for a player whose config was
 * written before calcite had a slab; and a pair they deleted is not put back.
 */
public final class CalciteSlabs implements FabricClientGameTest {

	@Override
	public void runTest(ClientGameTestContext context) {
		Smoke.run(context, "dirt-slab-justfatlard", session -> {
			if (SlabRegistry.getTerrainSlab(Blocks.CALCITE) != Blocks.CALCITE_SLAB) {
				throw new AssertionError("worldgen turns calcite into " + SlabRegistry.getTerrainSlab(Blocks.CALCITE) + ", not a calcite slab");
			}
			try {
				Path dir = Files.createTempDirectory("dirt-slab-config");
				Path old = dir.resolve("old.json");
				Files.writeString(old, """
					{"worldgen_enabled": true, "terrain_slabs": {"minecraft:stone": "minecraft:stone_slab"}}
					""");
				DirtSlabConfig upgraded = DirtSlabConfig.load(old);
				if (!"minecraft:calcite_slab".equals(upgraded.terrainSlabs.get("minecraft:calcite"))) {
					throw new AssertionError("a config from before calcite slabs did not gain calcite: " + upgraded.terrainSlabs);
				}
				if (upgraded.terrainSlabs.containsKey("minecraft:granite")) {
					throw new AssertionError("upgrading a config put back a pair its player had removed: " + upgraded.terrainSlabs);
				}
				if (!Files.readString(old).contains("minecraft:calcite_slab")) {
					throw new AssertionError("the upgraded config was not written back with calcite in it");
				}

				Path current = dir.resolve("current.json");
				Files.writeString(current, """
					{"worldgen_enabled": true, "defaults_version": 2, "terrain_slabs": {"minecraft:stone": "minecraft:stone_slab"}}
					""");
				DirtSlabConfig kept = DirtSlabConfig.load(current);
				if (kept.terrainSlabs.containsKey("minecraft:calcite")) {
					throw new AssertionError("calcite came back into a config whose player had deleted it: " + kept.terrainSlabs);
				}
			} catch (java.io.IOException e) {
				throw new AssertionError(e);
			}
			System.out.println("[dirt-slab test] PASSED CalciteSlabs");
		});
	}
}
