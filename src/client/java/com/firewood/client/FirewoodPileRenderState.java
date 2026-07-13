package com.firewood.client;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class FirewoodPileRenderState extends BlockEntityRenderState {
	private BlockPos pos = BlockPos.ZERO;
	private BlockState pileState = Blocks.AIR.defaultBlockState();

	public BlockPos getPos() {
		return pos;
	}

	public void setPos(BlockPos pos) {
		this.pos = pos.immutable();
	}

	public BlockState getPileState() {
		return pileState;
	}

	public void setPileState(BlockState pileState) {
		this.pileState = pileState;
	}
}
