package justfatlard.dirt_slab.gametest;

import justfatlard.dirt_slab.DirtSlabBlocks;
import justfatlard.pandorical.gametest.CreativePlacing;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;

/**
 * Each slab sits straight after its block in Natural Blocks, where vanilla keeps the dirts, as
 * vanilla follows a building block with its slab.
 */
public final class CreativeTabPlacing implements FabricClientGameTest {
	private static final String MOD_ID = "dirt-slab-justfatlard";

	@Override
	public void runTest(ClientGameTestContext context) {
		Smoke.run(context, MOD_ID, session -> CreativePlacing.check(session, MOD_ID)
			.after(CreativeModeTabs.NATURAL_BLOCKS, Items.GRASS_BLOCK, DirtSlabBlocks.GRASS_SLAB)
			.after(CreativeModeTabs.NATURAL_BLOCKS, Items.PODZOL, DirtSlabBlocks.PODZOL_SLAB)
			.after(CreativeModeTabs.NATURAL_BLOCKS, Items.MYCELIUM, DirtSlabBlocks.MYCELIUM_SLAB)
			.after(CreativeModeTabs.NATURAL_BLOCKS, Items.DIRT_PATH, DirtSlabBlocks.GRASS_PATH_SLAB)
			.after(CreativeModeTabs.NATURAL_BLOCKS, Items.DIRT, DirtSlabBlocks.DIRT_SLAB)
			.after(CreativeModeTabs.NATURAL_BLOCKS, Items.COARSE_DIRT, DirtSlabBlocks.COARSE_DIRT_SLAB)
			.after(CreativeModeTabs.NATURAL_BLOCKS, Items.ROOTED_DIRT, DirtSlabBlocks.ROOTED_DIRT_SLAB)
			.after(CreativeModeTabs.NATURAL_BLOCKS, Items.FARMLAND, DirtSlabBlocks.FARMLAND_SLAB)
			.after(CreativeModeTabs.NATURAL_BLOCKS, Items.MUD, DirtSlabBlocks.MUD_SLAB)
			.verify());
		System.out.println("[dirt-slab test] PASSED CreativeTabPlacing");
	}
}
