package com.firewood.client;

import com.firewood.block.FirewoodBerPieceBlock;
import com.firewood.block.FirewoodPileBlock;
import com.firewood.firewood.FirewoodType;
import com.firewood.registry.ModBlocks;
import com.firewood.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Picks {@link ModBlocks#FIREWOOD_BER_PIECE} {@link FirewoodBerPieceBlock#SLICE} (0–7): each JSON uses a small UV window
 * into vanilla log atlases — a random-looking chunk of bark / cut face, not the whole tile stretched.
 */
public final class FirewoodBerPieceVisual {
	private FirewoodBerPieceVisual() {
	}

	public static BlockState stateForPileSlot(BlockState pile, BlockPos pos, int slot) {
		long seed = pileOrientationSeed(pos, slot, pile);
		return baseState(pile.getValue(FirewoodPileBlock.WOOD), pile.getValue(FirewoodPileBlock.STRIPPED), seed);
	}

	public static BlockState stateForRackSlot(BlockPos pos, int slot, ItemStack stack) {
		long seed = rackOrientationSeed(pos, slot, stack);
		return baseState(ModItems.getFirewoodType(stack), ModItems.isStrippedFirewood(stack), seed);
	}

	/** Same seed as UV slice + {@link FirewoodPiecePose} (stable per slot). */
	public static long poseSeedPile(BlockPos pos, int slot, BlockState pile) {
		return pileOrientationSeed(pos, slot, pile);
	}

	/** Same seed as UV slice + {@link FirewoodPiecePose} (stable per slot). */
	public static long poseSeedRack(BlockPos pos, int slot, ItemStack stack) {
		return rackOrientationSeed(pos, slot, stack);
	}

	private static BlockState baseState(FirewoodType wood, boolean stripped, long seed) {
		int slice = Mth.positiveModulo(Long.hashCode(seed), 8);
		return ModBlocks.FIREWOOD_BER_PIECE.defaultBlockState()
				.setValue(FirewoodBerPieceBlock.SLICE, slice)
				.setValue(FirewoodBerPieceBlock.WOOD, wood)
				.setValue(FirewoodBerPieceBlock.STRIPPED, stripped);
	}

	/**
	 * World-agnostic: only {@link BlockPos} (plus {@code pos.asLong()}). Spreads X/Y/Z so neighbours do not share the
	 * same slice / pose pattern as strongly as with {@code pos.asLong()} alone.
	 */
	private static long positionMix(BlockPos pos) {
		long x = pos.getX();
		long y = pos.getY();
		long z = pos.getZ();
		return pos.asLong() ^ (x * 0x9E3779B97F4A7C15L) ^ (y * 0x85EBCA6B13421731L) ^ (z * 0xC2B2AE3D27D4EB4FL);
	}

	private static long pileOrientationSeed(BlockPos pos, int slot, BlockState pile) {
		long seed = positionMix(pos) ^ ((long) slot * 1099511628211L);
		if (pile.hasProperty(FirewoodPileBlock.WOOD)) {
			seed ^= (long) pile.getValue(FirewoodPileBlock.WOOD).ordinal() * 0x100000001b3L;
		}
		if (pile.hasProperty(FirewoodPileBlock.STRIPPED)) {
			seed ^= pile.getValue(FirewoodPileBlock.STRIPPED) ? 0x6A09E667F3BCC909L : 0;
		}
		return seed;
	}

	private static long rackOrientationSeed(BlockPos pos, int slot, ItemStack stack) {
		long seed = positionMix(pos) ^ ((long) slot * 1099511628211L);
		seed ^= (long) BuiltInRegistries.ITEM.getId(stack.getItem()) * 0x100000001b3L;
		return seed;
	}
}
