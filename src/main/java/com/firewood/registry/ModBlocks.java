package com.firewood.registry;

import com.firewood.Firewood;
import com.firewood.block.ChimneyBlock;
import com.firewood.block.ChimneyCapBlock;
import com.firewood.block.ChoppingBlock;
import com.firewood.block.FirewoodBerPieceBlock;
import com.firewood.block.FirewoodPileBlock;
import com.firewood.block.FirewoodRackBlock;
import com.firewood.block.FirewoodStoveBlock;
import com.firewood.block.MetalChimneyCapBlock;
import com.firewood.block.MetalSmokePipeBlock;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class ModBlocks {
	public static ChimneyBlock CHIMNEY;
	public static ChimneyCapBlock CHIMNEY_CAP;
	public static MetalSmokePipeBlock METAL_SMOKE_PIPE;
	public static MetalChimneyCapBlock METAL_CHIMNEY_CAP;
	public static Block WOOD_CHIPS_BLOCK;
	public static ChoppingBlock CHOPPING_BLOCK;
	public static FirewoodPileBlock FIREWOOD_PILE;
	/** Client BER only: per-slice UV variants; not obtainable / not used in world layout. */
	public static FirewoodBerPieceBlock FIREWOOD_BER_PIECE;
	public static FirewoodRackBlock FIREWOOD_RACK;
	public static FirewoodStoveBlock FIREWOOD_STOVE;

	private ModBlocks() {
	}

	public static void register() {
		ResourceKey<Block> chimneyKey = ResourceKey.create(
				Registries.BLOCK,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "chimney")
		);
		CHIMNEY = Registry.register(
				BuiltInRegistries.BLOCK,
				chimneyKey,
				new ChimneyBlock(chimneyKey)
		);

		ResourceKey<Block> chimneyCapKey = ResourceKey.create(
				Registries.BLOCK,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "chimney_cap")
		);
		CHIMNEY_CAP = Registry.register(
				BuiltInRegistries.BLOCK,
				chimneyCapKey,
				new ChimneyCapBlock(chimneyCapKey)
		);

		ResourceKey<Block> metalPipeKey = ResourceKey.create(
				Registries.BLOCK,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "metal_smoke_pipe")
		);
		METAL_SMOKE_PIPE = Registry.register(
				BuiltInRegistries.BLOCK,
				metalPipeKey,
				new MetalSmokePipeBlock(metalPipeKey)
		);

		ResourceKey<Block> metalCapKey = ResourceKey.create(
				Registries.BLOCK,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "metal_chimney_cap")
		);
		METAL_CHIMNEY_CAP = Registry.register(
				BuiltInRegistries.BLOCK,
				metalCapKey,
				new MetalChimneyCapBlock(metalCapKey)
		);

		ResourceKey<Block> woodChipsBlockKey = ResourceKey.create(
				Registries.BLOCK,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "wood_chips_block")
		);
		WOOD_CHIPS_BLOCK = Registry.register(
				BuiltInRegistries.BLOCK,
				woodChipsBlockKey,
				new Block(
						BlockBehaviour.Properties.of()
								.mapColor(MapColor.WOOD)
								.strength(0.7f)
								.sound(SoundType.GRASS)
								.setId(woodChipsBlockKey)
				)
		);

		ResourceKey<Block> choppingBlockKey = ResourceKey.create(
				Registries.BLOCK,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "chopping_block")
		);
		CHOPPING_BLOCK = Registry.register(
				BuiltInRegistries.BLOCK,
				choppingBlockKey,
				new ChoppingBlock(
						BlockBehaviour.Properties.of()
								.mapColor(MapColor.WOOD)
								.strength(2.0f)
								.sound(SoundType.WOOD)
								.noOcclusion()
								.setId(choppingBlockKey)
				)
		);

		ResourceKey<Block> firewoodPileKey = ResourceKey.create(
				Registries.BLOCK,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "firewood_pile")
		);
		FIREWOOD_PILE = Registry.register(
				BuiltInRegistries.BLOCK,
				firewoodPileKey,
				new FirewoodPileBlock(
						BlockBehaviour.Properties.of()
								.mapColor(MapColor.WOOD)
								.strength(0.5f)
								.sound(SoundType.WOOD)
								.noOcclusion()
								.pushReaction(PushReaction.DESTROY)
								.setId(firewoodPileKey)
				)
		);

		ResourceKey<Block> firewoodBerPieceKey = ResourceKey.create(
				Registries.BLOCK,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "firewood_ber_piece")
		);
		FIREWOOD_BER_PIECE = Registry.register(
				BuiltInRegistries.BLOCK,
				firewoodBerPieceKey,
				new FirewoodBerPieceBlock(
						BlockBehaviour.Properties.of()
								.mapColor(MapColor.WOOD)
								.sound(SoundType.WOOD)
								.noOcclusion()
								.noCollision()
								.noLootTable()
								.replaceable()
								.setId(firewoodBerPieceKey)
				)
		);

		ResourceKey<Block> firewoodRackKey = ResourceKey.create(
				Registries.BLOCK,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "firewood_rack")
		);
		FIREWOOD_RACK = Registry.register(
				BuiltInRegistries.BLOCK,
				firewoodRackKey,
				new FirewoodRackBlock(
						BlockBehaviour.Properties.of()
								.mapColor(MapColor.WOOD)
								.strength(2.5f)
								.sound(SoundType.WOOD)
								.noOcclusion()
								.setId(firewoodRackKey)
				)
		);

		ResourceKey<Block> firewoodStoveKey = ResourceKey.create(
				Registries.BLOCK,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "firewood_stove")
		);
		FIREWOOD_STOVE = Registry.register(
				BuiltInRegistries.BLOCK,
				firewoodStoveKey,
				new FirewoodStoveBlock(
						BlockBehaviour.Properties.of()
								.mapColor(MapColor.METAL)
								.strength(3.5f)
								.sound(SoundType.METAL)
								.lightLevel(state -> state.getValue(FirewoodStoveBlock.LIT) ? 13 : 0)
								.setId(firewoodStoveKey)
				)
		);
	}

	public static boolean isSmokeNode(BlockState state) {
		return state.is(CHIMNEY)
				|| state.is(CHIMNEY_CAP)
				|| state.is(METAL_SMOKE_PIPE)
				|| state.is(METAL_CHIMNEY_CAP);
	}

	public static boolean isSmokeOutletCap(BlockState state) {
		return state.is(CHIMNEY_CAP) || state.is(METAL_CHIMNEY_CAP);
	}

	public static boolean isVanillaSmokeSource(BlockState state) {
		return state.is(Blocks.FURNACE)
				|| state.is(Blocks.SMOKER)
				|| state.is(Blocks.BLAST_FURNACE)
				|| state.is(Blocks.CAMPFIRE)
				|| state.is(Blocks.SOUL_CAMPFIRE)
				|| state.is(FIREWOOD_STOVE);
	}
}
