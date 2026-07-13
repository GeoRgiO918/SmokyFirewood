package com.firewood.block.entity;

import com.firewood.block.FirewoodRackBlock;
import com.firewood.firewood.FirewoodStackInBlockLimits;
import com.firewood.registry.ModBlockEntities;
import com.firewood.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import java.util.Objects;

public class FirewoodRackBlockEntity extends BlockEntity implements net.minecraft.world.level.block.entity.ListBackedContainer, ItemOwner {
	/** One slot per pile cell; must match {@link FirewoodStackInBlockLimits#MAX_LOGS}. */
	public static final int SLOT_COUNT = FirewoodStackInBlockLimits.MAX_LOGS;

	private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);

	public FirewoodRackBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.FIREWOOD_RACK, pos, state);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		ContainerHelper.loadAllItems(input, items);
		compactSlotsTowardZero();
		if (level != null && !level.isClientSide()) {
			markDirtyAndSync();
		}
	}

	/** Packs non-empty stacks toward index 0 so fill order matches pile-style rendering after load or hopper pulls. */
	private boolean compactSlotsTowardZero() {
		int write = 0;
		boolean touched = false;
		for (int read = 0; read < SLOT_COUNT; read++) {
			ItemStack s = items.get(read);
			if (s.isEmpty()) {
				continue;
			}
			if (write != read) {
				items.set(write, s);
				items.set(read, ItemStack.EMPTY);
				touched = true;
			}
			write++;
		}
		return touched;
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		ItemStack removed = ContainerHelper.removeItem(items, slot, amount);
		if (!removed.isEmpty()) {
			markDirtyAndSync();
		}
		return removed;
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		setItemNoUpdate(slot, stack);
		markDirtyAndSync();
	}

	@Override
	public void setItemNoUpdate(int slot, ItemStack stack) {
		items.set(slot, stack);
		if (!stack.isEmpty()) {
			stack.limitSize(getMaxStackSize(stack));
		}
	}

	@Override
	public void setChanged() {
		if (level != null && !level.isClientSide()) {
			compactSlotsTowardZero();
		}
		super.setChanged();
		syncBlockEntityToClients();
	}

	public void markDirtyAndSync() {
		setChanged();
	}

	private int countFilledSlots() {
		int filled = 0;
		for (ItemStack stack : items) {
			if (!stack.isEmpty()) {
				filled++;
			}
		}
		return filled;
	}

	private void syncBlockEntityToClients() {
		Level currentLevel = this.level;
		if (currentLevel == null || currentLevel.isClientSide() || !(currentLevel instanceof ServerLevel serverLevel)) {
			return;
		}
		BlockState state = getBlockState();
		int filled = countFilledSlots();
		if (state.hasProperty(FirewoodRackBlock.FILLED) && state.getValue(FirewoodRackBlock.FILLED) != filled) {
			BlockState withFilled = state.setValue(FirewoodRackBlock.FILLED, filled);
			serverLevel.setBlock(worldPosition, withFilled, Block.UPDATE_ALL);
			state = withFilled;
		}
		serverLevel.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_ALL);
		ClientboundBlockEntityDataPacket packet = getUpdatePacket();
		if (packet == null) {
			return;
		}
		ChunkPos chunkPos = ChunkPos.containing(worldPosition);
		for (ServerPlayer player : serverLevel.getChunkSource().chunkMap.getPlayers(chunkPos, true)) {
			player.connection.send(packet);
		}
	}

	@Override
	public NonNullList<ItemStack> getItems() {
		return items;
	}

	@Override
	public boolean acceptsItemType(ItemStack stack) {
		return stack.isEmpty() || ModItems.isFirewood(stack);
	}

	@Override
	public int getMaxStackSize() {
		return 1;
	}

	@Override
	public boolean stillValid(Player player) {
		return player.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) <= 64;
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return saveWithoutMetadata(registries);
	}

	@Override
	public Level level() {
		return Objects.requireNonNull(this.getLevel());
	}

	@Override
	public Vec3 position() {
		return Vec3.atCenterOf(this.worldPosition);
	}

	@Override
	public float getVisualRotationYInDegrees() {
		BlockState st = this.getBlockState();
		if (st.hasProperty(FirewoodRackBlock.FACING)) {
			return st.getValue(FirewoodRackBlock.FACING).toYRot();
		}
		return 0.0f;
	}
}
