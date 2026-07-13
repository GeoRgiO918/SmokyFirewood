package com.firewood.mixin;

import com.firewood.registry.ModBlockEntities;
import com.firewood.registry.ModBlocks;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerFirewoodStoveMixin {
	@Shadow
	protected ClientLevel level;

	@Inject(method = "handleBlockEntityData", at = @At("RETURN"))
	private void firewood$invalidateStoveSectionAfterBlockEntityData(ClientboundBlockEntityDataPacket packet, CallbackInfo ci) {
		if (packet.getType() != ModBlockEntities.FIREWOOD_STOVE || this.level == null) {
			return;
		}
		firewood$markStoveSectionDirty(packet.getPos());
	}

	@Inject(method = "handleBlockUpdate", at = @At("RETURN"))
	private void firewood$invalidateStoveSectionAfterBlockUpdate(ClientboundBlockUpdatePacket packet, CallbackInfo ci) {
		if (this.level == null) {
			return;
		}
		BlockPos pos = packet.getPos();
		BlockState state = this.level.getBlockState(pos);
		if (state.is(ModBlocks.FIREWOOD_STOVE)) {
			firewood$markStoveSectionDirty(pos);
		}
	}

	private void firewood$markStoveSectionDirty(BlockPos pos) {
		this.level.setSectionDirtyWithNeighbors(pos.getX(), pos.getY(), pos.getZ());
	}
}
