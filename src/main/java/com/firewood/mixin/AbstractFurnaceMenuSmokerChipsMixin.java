package com.firewood.mixin;

import com.firewood.registry.ModItems;
import com.firewood.smoker.SmokerWoodChipsAccess;
import com.firewood.smoker.WoodChipsSlotMarker;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.SmokerMenu;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

import org.jetbrains.annotations.Nullable;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds the wood chips slot on both logical sides by hooking {@link AbstractFurnaceMenu} constructors.
 * In 26.1.x the superclass ctor gained RecipeType / ResourceKey / RecipeBookType parameters; {@link SmokerMenu}
 * uses both the short ctor (client) and the full ctor (block entity).
 */
@Mixin(AbstractFurnaceMenu.class)
public abstract class AbstractFurnaceMenuSmokerChipsMixin {
	/** Vanilla smoker slots: ingredient (56,17), fuel (56,53), result (116,35). Chips: right of ingredient so the flame sprite is not covered. */
	@Unique
	private static final int firewood$WOOD_CHIPS_SLOT_X = 76;
	@Unique
	private static final int firewood$WOOD_CHIPS_SLOT_Y = 17;
	/** Sprite {@code textures/gui/sprites/container/slot.png} — empty slot drawn when stack is empty (26.1+ {@code AbstractContainerScreen#extractSlot}). */
	@Unique
	private static final Identifier firewood$EMPTY_SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");

	@Unique
	private boolean firewood$woodChipsSlotAdded;

	@Inject(
			method = "<init>(Lnet/minecraft/world/inventory/MenuType;Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/world/inventory/RecipeBookType;ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/Container;Lnet/minecraft/world/inventory/ContainerData;)V",
			at = @At("TAIL")
	)
	private void firewood$addWoodChipsAfterFullInit(
			MenuType<?> menuType,
			RecipeType<?> recipeType,
			ResourceKey<?> recipePropertySetKey,
			RecipeBookType recipeBookType,
			int syncId,
			Inventory playerInventory,
			Container container,
			ContainerData containerData,
			CallbackInfo ci
	) {
		if (!((Object) this instanceof SmokerMenu)) {
			return;
		}
		firewood$addWoodChipsSlot(container);
	}

	@Inject(
			method = "<init>(Lnet/minecraft/world/inventory/MenuType;Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/world/inventory/RecipeBookType;ILnet/minecraft/world/entity/player/Inventory;)V",
			at = @At("TAIL")
	)
	private void firewood$addWoodChipsAfterShortInit(
			MenuType<?> menuType,
			RecipeType<?> recipeType,
			ResourceKey<?> recipePropertySetKey,
			RecipeBookType recipeBookType,
			int syncId,
			Inventory playerInventory,
			CallbackInfo ci
	) {
		if (!((Object) this instanceof SmokerMenu)) {
			return;
		}
		firewood$addWoodChipsSlot(null);
	}

	@Unique
	private void firewood$addWoodChipsSlot(Container container) {
		if (firewood$woodChipsSlotAdded) {
			return;
		}
		firewood$woodChipsSlotAdded = true;

		if (container instanceof SmokerWoodChipsAccess chipsAccess) {
			((AbstractContainerMenuAccessor) this).firewood$invokeAddSlot(
					new WoodChipsSmokerSlot(container, 3, firewood$WOOD_CHIPS_SLOT_X, firewood$WOOD_CHIPS_SLOT_Y, chipsAccess)
			);
			return;
		}

		SimpleContainer chipHolder = new SimpleContainer(1);
		((AbstractContainerMenuAccessor) this).firewood$invokeAddSlot(
				new WoodChipsSmokerSlot(chipHolder, 0, firewood$WOOD_CHIPS_SLOT_X, firewood$WOOD_CHIPS_SLOT_Y, null)
		);
	}

	@Unique
	private static final class WoodChipsSmokerSlot extends Slot implements WoodChipsSlotMarker {
		@Nullable
		private final SmokerWoodChipsAccess firewood$chipsAccess;

		WoodChipsSmokerSlot(Container container, int slot, int x, int y, @Nullable SmokerWoodChipsAccess chipsAccess) {
			super(container, slot, x, y);
			this.firewood$chipsAccess = chipsAccess;
		}

		@Override
		public Identifier getNoItemIcon() {
			return Identifier.withDefaultNamespace("container/slot");
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return stack.is(ModItems.WOOD_CHIPS);
		}

		@Override
		public ItemStack getItem() {
			if (firewood$chipsAccess != null) {
				return firewood$chipsAccess.firewood$getWoodChips();
			}
			return super.getItem();
		}

		@Override
		public void set(ItemStack stack) {
			if (firewood$chipsAccess != null) {
				firewood$chipsAccess.firewood$setWoodChips(stack);
				container.setChanged();
				return;
			}
			super.set(stack);
		}

		@Override
		public ItemStack remove(int amount) {
			if (firewood$chipsAccess != null) {
				ItemStack current = firewood$chipsAccess.firewood$getWoodChips();
				if (current.isEmpty()) {
					return ItemStack.EMPTY;
				}
				ItemStack removed = current.split(amount);
				firewood$chipsAccess.firewood$setWoodChips(current);
				container.setChanged();
				return removed;
			}
			return super.remove(amount);
		}

		@Override
		public boolean mayPickup(Player player) {
			if (firewood$chipsAccess != null) {
				return !firewood$chipsAccess.firewood$getWoodChips().isEmpty();
			}
			return super.mayPickup(player);
		}
	}
}
