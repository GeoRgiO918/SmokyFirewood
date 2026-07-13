package com.firewood.mixin;

import com.firewood.registry.ModBlockEntities;
import com.firewood.registry.ModBlocks;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerFirewoodRackMixin {
	@Shadow
	protected ClientLevel level;

	@Inject(method = "handleBlockEntityData", at = @At("RETURN"))
	private void firewood$invalidateRackSectionAfterBlockEntityData(ClientboundBlockEntityDataPacket packet, CallbackInfo ci) {
		if (packet.getType() != ModBlockEntities.FIREWOOD_RACK || this.level == null) {
			return;
		}
		firewood$markRackSectionDirty(packet.getPos());
	}

	@Inject(method = "handleBlockUpdate", at = @At("RETURN"))
	private void firewood$invalidateRackSectionAfterBlockUpdate(ClientboundBlockUpdatePacket packet, CallbackInfo ci) {
		if (this.level == null) {
			return;
		}
		BlockPos pos = packet.getPos();
		if (this.level.getBlockState(pos).is(ModBlocks.FIREWOOD_RACK)) {
			firewood$markRackSectionDirty(pos);
		}
	}

	private void firewood$markRackSectionDirty(BlockPos pos) {
		this.level.setSectionDirtyWithNeighbors(pos.getX(), pos.getY(), pos.getZ());
	}
}
