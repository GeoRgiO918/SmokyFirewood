package com.firewood.smoker;

/**
 * Marks the smoker wood-chips slot so the client can draw a sprite background when the stack is non-empty
 * (vanilla {@code extractSlot} only blits {@link net.minecraft.world.inventory.Slot#getNoItemIcon()} for empty stacks).
 */
public interface WoodChipsSlotMarker {
}
