package justfatlard.dirt_slab.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import justfatlard.dirt_slab.DirtSlabBlocks;
import justfatlard.dirt_slab.OffsetableSlab;
import justfatlard.dirt_slab.SlabRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * Mushrooms on terrain slabs, matching 26.4's vanilla rules.
 *
 * <p>Standing: a mushroom stands on a terrain slab the way it stands on any solid top, in any light.
 * A bottom slab's top face is not solid to vanilla, so without this a mushroom on one pops off.
 *
 * <p>Spreading: only in darkness (raw brightness below 13), except onto mycelium and podzol slabs,
 * which override the light requirement as their blocks do. A mushroom spreading onto a bottom slab
 * becomes the slab mushroom sitting down on it, not a vanilla one floating half a block up.
 */
@Mixin(MushroomBlock.class)
public class MushroomPlantMixin {
	@Inject(at = @At("HEAD"), method = "canSurvive", cancellable = true)
	public void canPlaceAt(BlockState state, LevelReader view, BlockPos pos, CallbackInfoReturnable<Boolean> info){
		if(SlabRegistry.isTerrainSlab(view.getBlockState(pos.below()).getBlock())) {
			info.setReturnValue(true);
		}
	}

	@Inject(at = @At("HEAD"), method = "canSpreadTo", cancellable = true)
	private static void canSpreadOntoSlab(LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> info) {
		Block ground = level.getBlockState(pos.below()).getBlock();
		if(!SlabRegistry.isTerrainSlab(ground) || !level.isEmptyBlock(pos)) return;
		if(ground == DirtSlabBlocks.MYCELIUM_SLAB || ground == DirtSlabBlocks.PODZOL_SLAB) {
			info.setReturnValue(true);
		} else {
			info.setReturnValue(level.getRawBrightness(pos, 0) < 13);
		}
	}

	@WrapOperation(method = "randomTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
	private boolean spreadAsSlabMushroom(ServerLevel level, BlockPos pos, BlockState state, int flags, Operation<Boolean> original) {
		BlockState ground = level.getBlockState(pos.below());
		Block slabMushroom = SlabRegistry.getPlantSlab(state.getBlock());
		if(slabMushroom != null && SlabRegistry.isTerrainSlab(ground.getBlock()) && ground.getBlock() instanceof SlabBlock) {
			boolean bottom = ground.getValue(SlabBlock.TYPE) == SlabType.BOTTOM;
			state = slabMushroom.defaultBlockState().setValue(OffsetableSlab.BOTTOM_OFFSET, bottom);
		}
		return original.call(level, pos, state, flags);
	}
}
