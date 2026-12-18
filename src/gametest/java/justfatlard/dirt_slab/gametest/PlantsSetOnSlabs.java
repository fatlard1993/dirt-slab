package justfatlard.dirt_slab.gametest;

import java.util.ArrayList;
import java.util.List;
import justfatlard.dirt_slab.DirtSlabBlocks;
import justfatlard.dirt_slab.OffsetableSlab;
import justfatlard.dirt_slab.SlabRegistry;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * A vanilla flower set straight into the world on a grass slab, as another mod's code sets one,
 * stands as the slab variant, sunk on a bottom slab; a tall flower set half by half stays whole.
 */
public final class PlantsSetOnSlabs implements FabricClientGameTest {

	@Override
	public void runTest(ClientGameTestContext context) {
		Smoke.run(context, "dirt-slab-justfatlard", session -> {
			List<String> wrong = new ArrayList<>();
			session.onServer(server -> {
				ServerLevel level = server.overworld();
				BlockPos flower = session.player().blockPosition().offset(3, 12, 0);
				BlockPos tall = flower.offset(3, 0, 0);
				BlockState bottom = DirtSlabBlocks.GRASS_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
				level.setBlockAndUpdate(flower.below(), bottom);
				level.setBlockAndUpdate(tall.below(), bottom);

				level.setBlockAndUpdate(flower, Blocks.POPPY.defaultBlockState());
				BlockState poppy = level.getBlockState(flower);
				if (!poppy.is(SlabRegistry.getPlantSlab(Blocks.POPPY)) || !poppy.getValue(OffsetableSlab.BOTTOM_OFFSET)) {
					wrong.add("a poppy set on a bottom grass slab became " + poppy);
				}

				level.setBlock(tall, Blocks.ROSE_BUSH.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER), 2);
				level.setBlock(tall.above(), Blocks.ROSE_BUSH.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER), 3);
				BlockState lower = level.getBlockState(tall);
				BlockState upper = level.getBlockState(tall.above());
				if (!lower.is(SlabRegistry.getPlantSlab(Blocks.ROSE_BUSH)) || !upper.is(lower.getBlock())
						|| upper.getValue(DoublePlantBlock.HALF) != DoubleBlockHalf.UPPER || !upper.getValue(OffsetableSlab.BOTTOM_OFFSET)) {
					wrong.add("a rose bush set on a bottom grass slab became " + lower + " under " + upper);
				}
			});
			if (!wrong.isEmpty()) throw new AssertionError(String.join("; ", wrong));
			System.out.println("[dirt-slab test] PASSED PlantsSetOnSlabs");
		});
	}
}
