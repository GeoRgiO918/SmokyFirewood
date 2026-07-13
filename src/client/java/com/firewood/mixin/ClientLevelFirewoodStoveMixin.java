package com.firewood.mixin;

import com.firewood.registry.ModBlocks;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class ClientLevelFirewoodStoveMixin {
	@Inject(method = "setServerVerifiedBlockState", at = @At("RETURN"))
	private void firewood$invalidateStoveSectionOnVerifiedBlockState(BlockPos pos, BlockState state, int flags, CallbackInfo ci) {
		if (state.is(ModBlocks.FIREWOOD_STOVE)) {
			ClientLevel level = (ClientLevel) (Object) this;
			level.setSectionDirtyWithNeighbors(pos.getX(), pos.getY(), pos.getZ());
		}
	}
}
