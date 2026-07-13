package com.firewood.block.entity;

import com.firewood.block.ChoppingBlock;
import com.firewood.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class ChoppingBlockEntity extends BlockEntity {
	private final NonNullList<ItemStack> logs = NonNullList.withSize(1, ItemStack.EMPTY);

	public ChoppingBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.CHOPPING_BLOCK, pos, state);
	}

	public ItemStack getLogStack() {
		normalizeStoredStack();
		return this.logs.get(0);
	}

	public boolean hasLogs() {
		normalizeStoredStack();
		return !this.logs.get(0).isEmpty();
	}

	public boolean canStore(ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		normalizeStoredStack();
		return this.logs.get(0).isEmpty();
	}

	public int insertFrom(ItemStack source) {
		if (source.isEmpty()) {
			return 0;
		}
		if (!canStore(source)) {
			return 0;
		}
		ItemStack stored = this.logs.get(0);
		if (!stored.isEmpty()) {
			return 0;
		}
		ItemStack movedStack = source.split(1);
		if (movedStack.isEmpty()) {
			return 0;
		}
		this.logs.set(0, movedStack);
		this.markDirtyAndSync();
		return 1;
	}

	public ItemStack removeAll() {
		normalizeStoredStack();
		ItemStack stored = this.logs.get(0);
		if (stored.isEmpty()) {
			return ItemStack.EMPTY;
		}
		ItemStack removed = stored;
		this.logs.set(0, ItemStack.EMPTY);
		this.markDirtyAndSync();
		return removed;
	}

	public ItemStack consumeOneLog() {
		normalizeStoredStack();
		ItemStack stored = this.logs.get(0);
		if (stored.isEmpty()) {
			return ItemStack.EMPTY;
		}
		ItemStack one = stored.split(1);
		if (stored.isEmpty()) {
			this.logs.set(0, ItemStack.EMPTY);
		}
		this.markDirtyAndSync();
		return one;
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, this.logs);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		ContainerHelper.loadAllItems(input, this.logs);
		normalizeStoredStack();
	}

	private void markDirtyAndSync() {
		this.setChanged();
		if (this.level != null) {
			BlockState state = this.getBlockState();
			if (state.hasProperty(ChoppingBlock.STORED_LOGS)) {
				int logsCount = hasLogs() ? 1 : 0;
				if (state.getValue(ChoppingBlock.STORED_LOGS) != logsCount) {
					BlockState withCount = state.setValue(ChoppingBlock.STORED_LOGS, logsCount);
					this.level.setBlock(this.worldPosition, withCount, 3);
					this.level.sendBlockUpdated(this.worldPosition, withCount, withCount, 3);
					return;
				}
			}
			this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
		}
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return saveWithoutMetadata(registries);
	}

	private void normalizeStoredStack() {
		ItemStack stored = this.logs.get(0);
		if (stored.isEmpty() || stored.getCount() <= 0) {
			this.logs.set(0, ItemStack.EMPTY);
			return;
		}
		if (stored.getCount() > 1) {
			stored.setCount(1);
		}
	}
}
