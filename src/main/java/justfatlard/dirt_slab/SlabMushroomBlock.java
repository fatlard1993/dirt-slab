package justfatlard.dirt_slab;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SlabMushroomBlock extends VegetationBlock implements OffsetableSlab {

	// Normal shape (same as vanilla mushroom)
	private static final VoxelShape SHAPE = Block.box(5.0, 0.0, 5.0, 11.0, 6.0, 11.0);
	private static final VoxelShape OFFSET_SHAPE = Block.box(5.0, -8.0, 5.0, 11.0, -2.0, 11.0);

	public SlabMushroomBlock(Properties settings) {
		super(settings);
		this.registerDefaultState(this.stateDefinition.any().setValue(BOTTOM_OFFSET, false));
	}


	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(BOTTOM_OFFSET);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		if (state.getValue(BOTTOM_OFFSET)) {
			return OFFSET_SHAPE;
		}
		return SHAPE;
	}

	@Override
	protected boolean mayPlaceOn(BlockState floor, BlockGetter world, BlockPos pos) {
		return SlabRegistry.isTerrainSlab(floor.getBlock());
	}

	/**
	 * Any terrain slab holds a mushroom, in any light: since 26.4 a mushroom stands on any solid top
	 * in daylight, and darkness only decides whether it spreads.
	 */
	@Override
	public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
		return SlabRegistry.isTerrainSlab(world.getBlockState(pos.below()).getBlock());
	}
}
