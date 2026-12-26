package justfatlard.dirt_slab.gametest;

import java.util.concurrent.atomic.AtomicReference;

import justfatlard.dirt_slab.DirtSlabBlocks;
import justfatlard.dirt_slab.SlabSnowLayerBlock;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.gamerules.GameRules;

/** Snow on a bottom slab lies as deep as snow on the full block beside it, at whatever depth the game rule sets, and none settles by a light. */
public final class SnowStopsAtTheRule implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		Smoke.run(context, "dirt-slab-justfatlard", session -> {
			AtomicReference<BlockPos> stood = new AtomicReference<>();
			session.onServer(server -> stood.set(session.player().blockPosition()));
			BlockPos slab = stood.get().offset(4, 20, 4), ground = slab.east(2), lit = slab.south(6);
			session.onServer(server -> {
				ServerLevel level = server.overworld();
				BlockState bottom = DirtSlabBlocks.DIRT_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
				level.setBlockAndUpdate(slab, bottom);
				level.setBlockAndUpdate(ground, Blocks.DIRT.defaultBlockState());
				level.setBlockAndUpdate(lit, bottom);
				level.setBlockAndUpdate(lit.east(), Blocks.GLOWSTONE.defaultBlockState());
				level.setBlockAndUpdate(lit.above().east(), Blocks.GLOWSTONE.defaultBlockState());
				var source = server.createCommandSourceStack().withSuppressedOutput();
				server.getCommands().performPrefixedCommand(source, "fillbiome %d %d %d %d %d %d minecraft:snowy_plains".formatted(
					slab.getX() - 4, slab.getY() - 4, slab.getZ() - 4, slab.getX() + 8, slab.getY() + 6, slab.getZ() + 10));
				server.getCommands().performPrefixedCommand(source, "weather rain");
				server.getCommands().performPrefixedCommand(source, "gamerule random_tick_speed 0");
			});
			session.waitTicks(140);
			// A whole chunk of slabs already as deep as the rule, left out in the snowfall itself.
			BlockPos corner = new BlockPos(stood.get().getX() & ~15, stood.get().getY() + 30, stood.get().getZ() & ~15);
			session.onServer(server -> {
				ServerLevel level = server.overworld();
				if (!level.isRaining()) throw new AssertionError("it is not snowing: the scene is wrong");
				level.getGameRules().set(GameRules.MAX_SNOW_ACCUMULATION_HEIGHT, 1, server);
				server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), "fillbiome %d %d %d %d %d %d minecraft:snowy_plains".formatted(
					corner.getX() - 4, corner.getY() - 4, corner.getZ() - 4, corner.getX() + 19, corner.getY() + 6, corner.getZ() + 19));
				BlockState bottom = DirtSlabBlocks.DIRT_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
				for (BlockPos at : BlockPos.betweenClosed(corner, corner.offset(15, 0, 15))) {
					level.setBlockAndUpdate(at, bottom);
					level.setBlockAndUpdate(at.above(), SlabSnowLayerBlock.createForSlab(bottom));
				}
			});
			session.waitTicks(400);
			session.onServer(server -> {
				ServerLevel level = server.overworld();
				int deeper = 0, laid = 0;
				for (BlockPos at : BlockPos.betweenClosed(corner, corner.offset(15, 0, 15))) {
					BlockState snow = level.getBlockState(at.above());
					if (snow.is(DirtSlabBlocks.SNOW_LAYER_SLAB)) laid++;
					if (snow.is(DirtSlabBlocks.SNOW_LAYER_SLAB) && snow.getValue(SlabSnowLayerBlock.LAYERS) > 1) deeper++;
				}
				if (laid != 256) throw new AssertionError("only " + laid + " of 256 slabs have snow: the scene is wrong");
				if (deeper > 0) throw new AssertionError("in twenty seconds of snow " + deeper + " of 256 slabs piled deeper than the rule");
				for (BlockPos at : BlockPos.betweenClosed(corner, corner.offset(15, 0, 15))) {
					level.removeBlock(at.above(), false);
					level.removeBlock(at, false);
				}
			});
			for (int deepest : new int[] {1, 3, 0}) session.onServer(server -> {
				ServerLevel level = server.overworld();
				if (!level.isRaining()) throw new AssertionError("it is not snowing: the scene is wrong");
				level.getGameRules().set(GameRules.MAX_SNOW_ACCUMULATION_HEIGHT, deepest, server);
				for (BlockPos at : new BlockPos[] {slab, ground, lit}) level.removeBlock(at.above(), false);
				for (int i = 0; i < 40; i++) for (BlockPos at : new BlockPos[] {slab, ground, lit}) level.tickPrecipitation(at);
				BlockState beside = level.getBlockState(ground.above()), on = level.getBlockState(slab.above());
				int want = beside.is(Blocks.SNOW) ? beside.getValue(SnowLayerBlock.LAYERS) : 0;
				if (want != deepest) throw new AssertionError("the game laid " + want + " on a full block with the rule at " + deepest + ": the scene is wrong");
				int got = on.is(DirtSlabBlocks.SNOW_LAYER_SLAB) ? on.getValue(SlabSnowLayerBlock.LAYERS) : 0;
				if (got != want) throw new AssertionError("with the rule at " + deepest + ", " + got + " layers lie on a slab");
				if (!level.getBlockState(lit.above()).isAir()) throw new AssertionError("snow settled beside a light");
			});
			// The weather's own ticks, not the test's: one more way in would lay it past the rule.
			session.onServer(server -> {
				server.overworld().getGameRules().set(GameRules.MAX_SNOW_ACCUMULATION_HEIGHT, 1, server);
				server.overworld().getGameRules().set(GameRules.RANDOM_TICK_SPEED, 2000, server);
			});
			session.waitTicks(100);
			session.onServer(server -> {
				server.overworld().getGameRules().set(GameRules.RANDOM_TICK_SPEED, 0, server);
				BlockState on = server.overworld().getBlockState(slab.above());
				if (!on.is(DirtSlabBlocks.SNOW_LAYER_SLAB)) throw new AssertionError("a snowfall laid nothing on a slab: " + on);
				if (on.getValue(SlabSnowLayerBlock.LAYERS) != 1) throw new AssertionError("a snowfall piled " + on.getValue(SlabSnowLayerBlock.LAYERS) + " layers on a slab");
			});
			System.out.println("[dirt-slab test] PASSED SnowStopsAtTheRule");
		});
	}
}
