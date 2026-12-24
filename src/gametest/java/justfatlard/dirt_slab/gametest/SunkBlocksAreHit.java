package justfatlard.dirt_slab.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import justfatlard.dirt_slab.DirtSlabBlocks;
import justfatlard.dirt_slab.SlabRegistry;
import justfatlard.dirt_slab.SlabSnowLayerBlock;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Aiming at the side of what is sunk onto a bottom slab hits it, not the slab behind it, and one hit
 * with a shovel takes the snow and leaves the slab.
 */
public final class SunkBlocksAreHit implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		Smoke.run(context, "dirt-slab-justfatlard", session -> {
			List<String> wrong = new ArrayList<>();
			AtomicReference<BlockPos> stood = new AtomicReference<>();
			session.onServer(server -> stood.set(session.player().blockPosition()));
			BlockPos slab = stood.get().offset(0, 20, 3);
			BlockPos above = slab.above();
			session.onServer(server -> {
				session.player().setGameMode(GameType.CREATIVE);
				session.player().setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SHOVEL));
				for (BlockPos floor : BlockPos.betweenClosed(slab.offset(-2, -1, -4), slab.offset(2, -1, 2))) {
					server.overworld().setBlockAndUpdate(floor, Blocks.STONE.defaultBlockState());
				}
			});

			// The game's first click may only take hold of the mouse, so it goes at nothing.
			context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
			session.waitTicks(5);

			for (Block ground : List.of(DirtSlabBlocks.DIRT_SLAB, DirtSlabBlocks.GRASS_SLAB, DirtSlabBlocks.GRASS_PATH_SLAB)) {
				BlockState bottom = ground.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
				double top = ground == DirtSlabBlocks.GRASS_PATH_SLAB ? 7 / 16.0 : 0.5;
				for (int layers : new int[]{1, 2, 4, 8}) {
					BlockState snow = SlabSnowLayerBlock.createForSlab(bottom).setValue(SlabSnowLayerBlock.LAYERS, layers);
					String what = layers + " layers of snow on " + ground;
					place(session, slab, bottom, snow);

					aim(session, slab, 0.25);
					expect(context, wrong, slab, "the side of the slab under " + what);
					aim(session, slab, top + Math.min(layers, 4) / 16.0);
					expect(context, wrong, above, "the side of " + what);

					context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
					session.waitTicks(5);
					session.onServer(server -> {
						ServerLevel level = server.overworld();
						if (!level.getBlockState(slab).is(ground)) wrong.add("a hit on " + what + " took the slab");
						if (!level.getBlockState(above).isAir()) wrong.add("a hit on " + what + " left the snow");
					});
				}
			}

			BlockState dirt = DirtSlabBlocks.DIRT_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
			place(session, slab, dirt, Blocks.OAK_SAPLING.defaultBlockState());
			session.onServer(server -> {
				if (!server.overworld().getBlockState(above).is(SlabRegistry.getPlantSlab(Blocks.OAK_SAPLING))) wrong.add("no sapling stood");
			});
			aim(session, slab, 0.75);
			expect(context, wrong, above, "a sapling's side");

			if (!wrong.isEmpty()) throw new AssertionError(String.join("; ", wrong));
			System.out.println("[dirt-slab test] PASSED SunkBlocksAreHit");
		});
	}

	private static void place(Smoke.Session session, BlockPos slab, BlockState ground, BlockState on) {
		session.onServer(server -> {
			server.overworld().setBlockAndUpdate(slab.above(), Blocks.AIR.defaultBlockState());
			server.overworld().setBlockAndUpdate(slab, ground);
			server.overworld().setBlockAndUpdate(slab.above(), on);
		});
	}

	/** Stands two blocks back on the slab's floor and looks at its near face, {@code height} up from its foot. */
	private static void aim(Smoke.Session session, BlockPos slab, double height) {
		double x = slab.getX() + 0.5;
		double feet = slab.getY();
		double z = slab.getZ() - 2.0;
		session.onServer(server -> {
			double drop = session.player().getEyeHeight() - height;
			float pitch = (float) Math.toDegrees(Math.atan2(drop, slab.getZ() - z));
			session.player().connection.teleport(x, feet, z, 0.0F, pitch);
		});
		session.waitTicks(5);
	}

	private static void expect(ClientGameTestContext context, List<String> wrong, BlockPos want, String what) {
		String hit = context.computeOnClient(client -> client.hitResult instanceof BlockHitResult block
			? block.getBlockPos().equals(want) ? "" : client.level.getBlockState(block.getBlockPos()) + " at " + block.getBlockPos()
			: String.valueOf(client.hitResult));
		if (!hit.isEmpty()) wrong.add("aiming at " + what + " hits " + hit);
	}
}
