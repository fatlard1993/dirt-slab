package justfatlard.dirt_slab.gametest;

import justfatlard.dirt_slab.DirtSlabBlocks;
import justfatlard.pandorical.gametest.CreativePlacing;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;

/**
 * This mod loads, its mixins bind, and a world comes up with it installed.
 *
 * <p>Nothing is asserted beyond getting there, and getting there proves most of it: a mixin that no
 * longer applies refuses the mod outright, a registration that throws takes the client down, and a
 * datapack that will not parse fails the world. Anything this mod can only be caught doing with a
 * player in hand belongs in the body of {@link Smoke#run}, added here when there is something
 * worth watching for.
 */
public final class SmokeTest implements FabricClientGameTest {
	private static final String MOD_ID = "dirt-slab-justfatlard";

	@Override
	public void runTest(ClientGameTestContext context) {
		Smoke.run(context, "dirt-slab-justfatlard", session -> {
			CreativePlacing.check(session, MOD_ID)
				.after(CreativeModeTabs.NATURAL_BLOCKS, Items.GRASS_BLOCK, DirtSlabBlocks.GRASS_SLAB)
				.after(CreativeModeTabs.NATURAL_BLOCKS, Items.PODZOL, DirtSlabBlocks.PODZOL_SLAB)
				.after(CreativeModeTabs.NATURAL_BLOCKS, Items.MYCELIUM, DirtSlabBlocks.MYCELIUM_SLAB)
				.after(CreativeModeTabs.NATURAL_BLOCKS, Items.DIRT_PATH, DirtSlabBlocks.GRASS_PATH_SLAB)
				.after(CreativeModeTabs.NATURAL_BLOCKS, Items.DIRT, DirtSlabBlocks.DIRT_SLAB)
				.after(CreativeModeTabs.NATURAL_BLOCKS, Items.COARSE_DIRT, DirtSlabBlocks.COARSE_DIRT_SLAB)
				.after(CreativeModeTabs.NATURAL_BLOCKS, Items.ROOTED_DIRT, DirtSlabBlocks.ROOTED_DIRT_SLAB)
				.after(CreativeModeTabs.NATURAL_BLOCKS, Items.FARMLAND, DirtSlabBlocks.FARMLAND_SLAB)
				.after(CreativeModeTabs.NATURAL_BLOCKS, Items.MUD, DirtSlabBlocks.MUD_SLAB)
				.verify();
		});
	}
}
