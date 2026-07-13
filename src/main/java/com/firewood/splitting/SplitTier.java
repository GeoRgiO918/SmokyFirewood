package com.firewood.splitting;

import com.firewood.registry.ModItems;

import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public enum SplitTier {
	MISS,
	POOR,
	GOOD,
	EXCELLENT;

	public List<ItemStack> dropStacks(net.minecraft.world.item.Item firewoodItem) {
		List<ItemStack> stacks = new ArrayList<>();
		switch (this) {
			case EXCELLENT -> {
				stacks.add(new ItemStack(firewoodItem, 8));
				stacks.add(new ItemStack(ModItems.WOOD_CHIPS, 1));
			}
			case GOOD -> {
				stacks.add(new ItemStack(firewoodItem, 5));
				stacks.add(new ItemStack(ModItems.WOOD_CHIPS, 3));
			}
			case POOR -> {
				stacks.add(new ItemStack(firewoodItem, 2));
				stacks.add(new ItemStack(ModItems.WOOD_CHIPS, 6));
			}
			case MISS -> {
				stacks.add(new ItemStack(firewoodItem, 1));
				stacks.add(new ItemStack(ModItems.WOOD_CHIPS, 8));
			}
		}
		return stacks;
	}
}
