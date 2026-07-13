package com.firewood.mixin;

import com.firewood.world.HiveSmokerHelper;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BeehiveBlockEntity.class)
public abstract class BeehiveBlockEntityMixin {
	@Inject(method = "isSedated", at = @At("HEAD"), cancellable = true)
	private void firewood$smokedByCopperBeeSmoker(CallbackInfoReturnable<Boolean> cir) {
		BeehiveBlockEntity self = (BeehiveBlockEntity) (Object) this;
		Level level = self.getLevel();
		if (level != null && HiveSmokerHelper.isSmoked(level, self.getBlockPos())) {
			cir.setReturnValue(true);
		}
	}
}
