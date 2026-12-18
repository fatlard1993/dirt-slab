package justfatlard.dirt_slab.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import justfatlard.dirt_slab.SlabRegistry;
import justfatlard.dirt_slab.SlabTallFlowerBlock;
import justfatlard.dirt_slab.SlabTallPlantBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.TallFlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * A vanilla plant set straight into the live world on a terrain slab, by another mod or by code
 * that never goes through placement, takes its slab variant there, as worldgen's do. A tall plant's
 * upper half set over a slab variant's lower half joins it.
 */
@Mixin(Level.class)
public class LevelPlantMixin {
	@ModifyVariable(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z",
		at = @At("HEAD"), ordinal = 0, argsOnly = true)
	private BlockState slabVariant(BlockState state, BlockPos pos) {
		Block block = state.getBlock();
		if (!((Object) this instanceof ServerLevel level) || !SlabRegistry.isVegetation(block)) return state;
		BlockState below = level.getBlockState(pos.below());
		if ((block instanceof DoublePlantBlock || block instanceof TallFlowerBlock)
			&& state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER) {
			boolean slabLower = below.getBlock() instanceof SlabTallPlantBlock || below.getBlock() instanceof SlabTallFlowerBlock;
			return slabLower && below.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.LOWER
				? below.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER) : state;
		}
		return SlabRegistry.plantOver(state, below);
	}
}
