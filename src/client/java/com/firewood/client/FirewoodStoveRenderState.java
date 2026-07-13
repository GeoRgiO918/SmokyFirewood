package com.firewood.client;

import com.firewood.block.entity.FirewoodStoveBlockEntity;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class FirewoodStoveRenderState extends BlockEntityRenderState {
	private BlockPos pos = BlockPos.ZERO;
	private BlockState stoveState = Blocks.AIR.defaultBlockState();
	private final ItemStack[] foodItems = new ItemStack[FirewoodStoveBlockEntity.FOOD_SLOTS];
	private final ItemStackRenderState[] foodRenderStates = new ItemStackRenderState[FirewoodStoveBlockEntity.FOOD_SLOTS];

	public FirewoodStoveRenderState() {
		for (int i = 0; i < foodItems.length; i++) {
			foodItems[i] = ItemStack.EMPTY;
			foodRenderStates[i] = new ItemStackRenderState();
		}
	}

	public BlockPos getPos() {
		return pos;
	}

	public void setPos(BlockPos pos) {
		this.pos = pos.immutable();
	}

	public BlockState getStoveState() {
		return stoveState;
	}

	public void setStoveState(BlockState stoveState) {
		this.stoveState = stoveState;
	}

	public ItemStack getFoodItem(int foodIndex) {
		return foodItems[foodIndex];
	}

	public void setFoodItem(int foodIndex, ItemStack stack) {
		foodItems[foodIndex] = stack.isEmpty() ? ItemStack.EMPTY : stack.copy();
	}

	public ItemStackRenderState getFoodRenderState(int foodIndex) {
		return foodRenderStates[foodIndex];
	}
}
