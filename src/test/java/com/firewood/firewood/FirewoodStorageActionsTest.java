package com.firewood.firewood;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FirewoodStorageActionsTest {
	@Test
	void allowsInsertWhenSelectedSlotIsEmpty() {
		ItemStack selected = ItemStack.EMPTY;
		ItemStack incoming = new ItemStack(Items.STICK, 1);

		assertTrue(FirewoodStorageActions.canInsertIntoSelectedStack(selected, incoming));
		ItemStack merged = FirewoodStorageActions.mergedSelectedStack(selected, incoming);
		assertEquals(Items.STICK, merged.getItem());
		assertEquals(1, merged.getCount());
	}

	@Test
	void allowsMergeWhenSameItemAndSpaceAvailable() {
		ItemStack selected = new ItemStack(Items.STICK, 12);
		ItemStack incoming = new ItemStack(Items.STICK, 1);

		assertTrue(FirewoodStorageActions.canInsertIntoSelectedStack(selected, incoming));
		ItemStack merged = FirewoodStorageActions.mergedSelectedStack(selected, incoming);
		assertEquals(13, merged.getCount());
	}

	@Test
	void deniesMergeWhenDifferentItem() {
		ItemStack selected = new ItemStack(Items.STICK, 12);
		ItemStack incoming = new ItemStack(Items.OAK_LOG, 1);

		assertFalse(FirewoodStorageActions.canInsertIntoSelectedStack(selected, incoming));
	}

	@Test
	void deniesMergeWhenSelectedStackIsFull() {
		ItemStack selected = new ItemStack(Items.STICK, 64);
		ItemStack incoming = new ItemStack(Items.STICK, 1);

		assertFalse(FirewoodStorageActions.canInsertIntoSelectedStack(selected, incoming));
	}
}
