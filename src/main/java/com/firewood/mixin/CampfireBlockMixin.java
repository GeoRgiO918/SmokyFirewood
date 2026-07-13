package com.firewood.mixin;

import com.firewood.world.BurnerEffects;
import com.firewood.world.HiveSmokerHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CampfireBlock.class)
public abstract class CampfireBlockMixin {
	@Inject(method = "isSmokeyPos", at = @At("HEAD"), cancellable = true)
	private static void firewood$copperBeeSmokerSedatesHive(Level level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
		if (HiveSmokerHelper.isSmoked(level, pos)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "getTicker", at = @At("RETURN"), cancellable = true)
	private static <T extends BlockEntity> void firewood$wrapCampfireTicker(
			Level level,
			BlockState state,
			BlockEntityType<T> blockEntityType,
			CallbackInfoReturnable<BlockEntityTicker<T>> cir
	) {
		BlockEntityTicker<T> original = cir.getReturnValue();
		if (original == null) {
			return;
		}
		cir.setReturnValue((world, pos, blockState, blockEntity) -> {
			original.tick(world, pos, blockState, blockEntity);
			if (world instanceof ServerLevel serverLevel
					&& blockState.hasProperty(CampfireBlock.LIT)
					&& blockState.getValue(CampfireBlock.LIT)) {
				BurnerEffects.applyCampfireSmokeAndHazard(serverLevel, pos, pos.above(), true);
			}
		});
	}
}
