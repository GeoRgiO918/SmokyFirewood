package com.firewood.client;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;

public final class ChoppingBlockRenderState extends BlockEntityRenderState {
	private ItemStack logStack = ItemStack.EMPTY;
	private int logCount;
	private BlockPos pos = BlockPos.ZERO;

	public ItemStack getLogStack() {
		return logStack;
	}

	public void setLogStack(ItemStack logStack) {
		this.logStack = logStack;
	}

	public int getLogCount() {
		return logCount;
	}

	public void setLogCount(int logCount) {
		this.logCount = logCount;
	}

	public BlockPos getPos() {
		return pos;
	}

	public void setPos(BlockPos pos) {
		this.pos = pos;
	}
}
