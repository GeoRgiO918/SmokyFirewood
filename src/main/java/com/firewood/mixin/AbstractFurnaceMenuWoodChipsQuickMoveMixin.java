package com.firewood.mixin;

import com.firewood.registry.ModItems;
import com.firewood.smoker.WoodChipsSlotMarker;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.SmokerMenu;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Wood chips slot is appended after player inventory slots; vanilla {@link AbstractFurnaceMenu#quickMoveStack}
 * never targets it, so shift-click to/from that slot does nothing.
 */
@Mixin(AbstractFurnaceMenu.class)
public abstract class AbstractFurnaceMenuWoodChipsQuickMoveMixin {
	@Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
	private void firewood$quickMoveWoodChips(Player player, int slotIndex, CallbackInfoReturnable<ItemStack> cir) {
		if (!((Object) this instanceof SmokerMenu)) {
			return;
		}
		AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
		AbstractContainerMenuAccessor transfer = (AbstractContainerMenuAccessor) menu;
		if (slotIndex < 0 || slotIndex >= menu.slots.size()) {
			return;
		}
		Slot slot = menu.slots.get(slotIndex);
		if (slot == null || !slot.hasItem()) {
			return;
		}

		int chipsMenuIndex = firewood$woodChipsMenuIndex(menu);
		if (chipsMenuIndex < 0) {
			return;
		}

		ItemStack stack = slot.getItem();
		ItemStack original = stack.copy();

		if (slot instanceof WoodChipsSlotMarker) {
			if (!transfer.firewood$invokeMoveItemStackTo(stack, 3, chipsMenuIndex, true)) {
				cir.setReturnValue(ItemStack.EMPTY);
				return;
			}
			slot.set(stack);
			cir.setReturnValue(original);
			return;
		}

		if (slotIndex >= 3 && slotIndex < chipsMenuIndex && stack.is(ModItems.WOOD_CHIPS)) {
			Slot chipsSlot = menu.slots.get(chipsMenuIndex);
			if (chipsSlot.mayPlace(stack) && transfer.firewood$invokeMoveItemStackTo(stack, chipsMenuIndex, chipsMenuIndex + 1, false)) {
				slot.set(stack);
				cir.setReturnValue(original);
			}
		}
	}

	@Unique
	private static int firewood$woodChipsMenuIndex(AbstractContainerMenu menu) {
		for (int i = 0; i < menu.slots.size(); i++) {
			if (menu.slots.get(i) instanceof WoodChipsSlotMarker) {
				return i;
			}
		}
		return -1;
	}
}
