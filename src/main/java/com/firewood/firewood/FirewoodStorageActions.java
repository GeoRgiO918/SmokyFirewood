package com.firewood.firewood;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;

/**
 * Shared interaction helpers for firewood storages (pile/rack/chopping block).
 * Keeps "give item to player" and feedback side-effects consistent.
 */
public final class FirewoodStorageActions {
	private FirewoodStorageActions() {
	}

	public static void giveOrDrop(Player player, ItemStack stack) {
		if (stack.isEmpty()) {
			return;
		}
		if (!player.addItem(stack)) {
			player.drop(stack, false);
		}
	}

	public static void playSound(Level level, BlockPos pos, SoundEvent sound, float volume, float pitch) {
		level.playSound(null, pos, sound, SoundSource.BLOCKS, volume, pitch);
	}

	public static InteractionResult handledResult(Level level) {
		return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
	}

	public static boolean canInsertIntoSelectedSlot(Player player, ItemStack stack) {
		Inventory inv = player.getInventory();
		int selectedSlot = inv.getSelectedSlot();
		ItemStack selected = inv.getItem(selectedSlot);
		return canInsertIntoSelectedStack(selected, stack);
	}

	public static boolean canInsertIntoSelectedStack(ItemStack selected, ItemStack stack) {
		if (stack.isEmpty()) {
			return true;
		}
		if (selected.isEmpty()) {
			return true;
		}
		if (!ItemStack.isSameItemSameComponents(selected, stack)) {
			return false;
		}
		return selected.getCount() + stack.getCount() <= selected.getMaxStackSize();
	}

	public static boolean insertIntoSelectedSlot(Player player, ItemStack stack) {
		Inventory inv = player.getInventory();
		int selectedSlot = inv.getSelectedSlot();
		ItemStack selected = inv.getItem(selectedSlot);
		if (!canInsertIntoSelectedStack(selected, stack)) {
			return false;
		}
		inv.setItem(selectedSlot, mergedSelectedStack(selected, stack));
		inv.setChanged();
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.containerMenu.broadcastChanges();
		}
		return true;
	}

	public static ItemStack mergedSelectedStack(ItemStack selected, ItemStack stack) {
		if (stack.isEmpty()) {
			return selected.copy();
		}
		if (selected.isEmpty()) {
			return stack.copy();
		}
		ItemStack merged = selected.copy();
		merged.grow(stack.getCount());
		return merged;
	}
}
