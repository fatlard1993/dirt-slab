package justfatlard.dirt_slab.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import justfatlard.dirt_slab.DirtSlabBlocks;
import justfatlard.dirt_slab.SlabRegistry;
import justfatlard.dirt_slab.SlabSnowLayerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;

@Mixin(ServerLevel.class)
public class ServerWorldMixin {

	/**
	 * Snow falls on a bottom slab as the game has it fall on a full block: where and as often as its
	 * own snow does, no deeper than the {@code max_snow_accumulation_height} game rule, and not beside
	 * a light that would melt it. The game's own snow layer cannot stand on a bottom slab, so where
	 * this one lands the game has just laid nothing.
	 */
	@Inject(method = "tickPrecipitation", at = @At("TAIL"))
	private void dirtSlab$snowOnSlabs(BlockPos pos, CallbackInfo ci) {
		ServerLevel world = (ServerLevel)(Object)this;
		if (!world.isRaining()) return;
		int deepest = Math.min(world.getGameRules().get(GameRules.MAX_SNOW_ACCUMULATION_HEIGHT), 8);
		if (deepest <= 0) return;

		// The top block that blocks motion, or the place above it: either may be the slab.
		BlockPos top = world.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos);
		BlockPos slab = isBottomSlab(world.getBlockState(top)) ? top : top.below();
		BlockState slabState = world.getBlockState(slab);
		if (!isBottomSlab(slabState)) return;

		BlockPos snowPos = slab.above();
		if (world.getBiome(snowPos).value().getPrecipitationAt(snowPos, world.getSeaLevel()) != Biome.Precipitation.SNOW) return;
		if (world.getBrightness(LightLayer.BLOCK, snowPos) >= 10) return;

		BlockState there = world.getBlockState(snowPos);
		if (there.isAir()) {
			world.setBlockAndUpdate(snowPos, SlabSnowLayerBlock.createForSlab(slabState));
		} else if (there.is(DirtSlabBlocks.SNOW_LAYER_SLAB) && there.getValue(SlabSnowLayerBlock.LAYERS) < deepest) {
			BlockState deeper = there.setValue(SlabSnowLayerBlock.LAYERS, there.getValue(SlabSnowLayerBlock.LAYERS) + 1);
			Block.pushEntitiesUp(there, deeper, world, snowPos);
			world.setBlockAndUpdate(snowPos, deeper);
		}
	}

	private static boolean isBottomSlab(BlockState state) {
		return SlabRegistry.isTerrainSlab(state.getBlock()) && state.hasProperty(SlabBlock.TYPE)
			&& state.getValue(SlabBlock.TYPE) == SlabType.BOTTOM;
	}
}
