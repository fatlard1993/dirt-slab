package justfatlard.dirt_slab.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import justfatlard.dirt_slab.SlabRegistry;
import justfatlard.dirt_slab.SlabTallFlowerBlock;
import justfatlard.dirt_slab.SlabTallPlantBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.TallFlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * Intercepts setBlockState calls during worldgen (ChunkRegion) and swaps
 * vanilla plants for slab variants when placed on our terrain slabs.
 */
@Mixin(WorldGenRegion.class)
public class ChunkRegionMixin {

	@ModifyVariable(method = "setBlock", at = @At("HEAD"), ordinal = 0, argsOnly = true)
	private BlockState modifyPlantState(BlockState state, BlockPos pos) {
		Block block = state.getBlock();

		// Handle orphaned upper halves of tall plants/flowers placed above our slab variants
		if ((block instanceof DoublePlantBlock || block instanceof TallFlowerBlock) &&
			state.hasProperty(DoublePlantBlock.HALF) &&
			state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER) {
			WorldGenRegion self = (WorldGenRegion)(Object)this;
			BlockState belowState = self.getBlockState(pos.below());
			Block belowBlock = belowState.getBlock();
			if (belowBlock instanceof SlabTallPlantBlock || belowBlock instanceof SlabTallFlowerBlock) {
				return Blocks.AIR.defaultBlockState();
			}
		}

		WorldGenRegion self = (WorldGenRegion)(Object)this;
		return SlabRegistry.plantOver(state, self.getBlockState(pos.below()));
	}
}
