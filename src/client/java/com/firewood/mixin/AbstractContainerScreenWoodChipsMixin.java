package com.firewood.mixin;

import com.firewood.smoker.WoodChipsSlotMarker;

import com.mojang.blaze3d.pipeline.RenderPipeline;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.SmokerMenu;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenWoodChipsMixin {
	private static final Identifier firewood$SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");

	@Inject(
			method = "extractSlot",
			at = @At(
					value = "INVOKE",
					shift = At.Shift.BEFORE,
					target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;item(Lnet/minecraft/world/item/ItemStack;III)V"
			)
	)
	private void firewood$drawWoodChipsSlotBackgroundBehindItem(
			GuiGraphicsExtractor graphics,
			Slot slot,
			int mouseX,
			int mouseY,
			CallbackInfo ci
	) {
		if (!(slot instanceof WoodChipsSlotMarker)) {
			return;
		}
		AbstractContainerScreen<?> self = (AbstractContainerScreen<?>) (Object) this;
		if (!(((MenuAccess<?>) self).getMenu() instanceof SmokerMenu)) {
			return;
		}
		RenderPipeline pipeline = RenderPipelines.GUI_TEXTURED;
		graphics.blitSprite(pipeline, firewood$SLOT_SPRITE, slot.x, slot.y, 16, 16);
	}
}
