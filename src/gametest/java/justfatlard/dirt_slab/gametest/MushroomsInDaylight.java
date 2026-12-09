package justfatlard.dirt_slab.gametest;

import java.util.ArrayList;
import java.util.List;
import justfatlard.dirt_slab.DirtSlabBlocks;
import justfatlard.dirt_slab.OffsetableSlab;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * A mushroom stands on a dirt slab in full daylight, as it has stood on a dirt block since 26.4;
 * darkness only decides whether it spreads.
 */
public final class MushroomsInDaylight implements FabricClientGameTest {

	@Override
	public void runTest(ClientGameTestContext context) {
		Smoke.run(context, "dirt-slab-justfatlard", session -> {
			BlockPos[] at = new BlockPos[2];
			session.onServer(server -> {
				ServerLevel level = server.overworld();
				// Open sky, well above the flat world's ground, in the player's own loaded column.
				BlockPos lit = session.player().blockPosition().offset(3, 12, 0);
				BlockPos dark = lit.offset(6, 0, 0);
				level.setBlockAndUpdate(lit.below(), DirtSlabBlocks.DIRT_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM));
				// A shut stone box around the dark spot, its floor a dirt slab.
				for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) for (int dz = -1; dz <= 1; dz++) {
					level.setBlockAndUpdate(dark.offset(dx, dy, dz), Blocks.STONE.defaultBlockState());
				}
				level.setBlockAndUpdate(dark, Blocks.AIR.defaultBlockState());
				level.setBlockAndUpdate(dark.below(), DirtSlabBlocks.DIRT_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM));
				at[0] = lit;
				at[1] = dark;
			});
			session.waitTicks(10);

			List<String> wrong = new ArrayList<>();
			session.onServer(server -> {
				ServerLevel level = server.overworld();
				BlockPos lit = at[0];
				BlockPos dark = at[1];
				int light = level.getRawBrightness(lit, 0);
				if (light < 13) throw new AssertionError("the daylit spot is only at brightness " + light + "; the test needs 13 or more");
				int gloom = level.getRawBrightness(dark, 0);
				if (gloom >= 13) throw new AssertionError("the boxed spot is at brightness " + gloom + "; the test needs below 13");

				// The slab mushroom, as placing a mushroom on a bottom dirt slab makes it.
				level.setBlockAndUpdate(lit, DirtSlabBlocks.RED_MUSHROOM_SLAB.defaultBlockState().setValue(OffsetableSlab.BOTTOM_OFFSET, true));
				// A neighbour changing asks the mushroom whether it can still stand.
				level.setBlockAndUpdate(lit.relative(Direction.EAST), Blocks.STONE.defaultBlockState());
				level.setBlockAndUpdate(lit.relative(Direction.EAST), Blocks.AIR.defaultBlockState());
				if (!level.getBlockState(lit).is(DirtSlabBlocks.RED_MUSHROOM_SLAB)) {
					wrong.add("a mushroom on a dirt slab in daylight (brightness " + light + ") popped off, became " + level.getBlockState(lit));
				}
				if (!Blocks.BROWN_MUSHROOM.defaultBlockState().canSurvive(level, lit)) {
					wrong.add("a vanilla brown mushroom says it cannot stand on a dirt slab in daylight");
				}

				// Spreading still wants the dark.
				level.setBlockAndUpdate(lit, Blocks.AIR.defaultBlockState());
				if (MushroomBlock.canSpreadTo(level, lit)) {
					wrong.add("a mushroom could spread onto a dirt slab in daylight");
				}
				if (!MushroomBlock.canSpreadTo(level, dark)) {
					wrong.add("a mushroom could not spread onto a dirt slab in the dark");
				}
				level.setBlockAndUpdate(lit.below(), DirtSlabBlocks.MYCELIUM_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM));
				if (!MushroomBlock.canSpreadTo(level, lit)) {
					wrong.add("a mushroom could not spread onto a mycelium slab in daylight");
				}
			});
			if (!wrong.isEmpty()) throw new AssertionError(String.join("; ", wrong));
			System.out.println("[dirt-slab test] PASSED MushroomsInDaylight");
		});
	}
}
