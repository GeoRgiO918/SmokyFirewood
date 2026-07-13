package com.firewood.registry;

import com.firewood.Firewood;
import com.firewood.block.entity.ChoppingBlockEntity;
import com.firewood.block.entity.FirewoodPileBlockEntity;
import com.firewood.block.entity.FirewoodRackBlockEntity;
import com.firewood.block.entity.FirewoodStoveBlockEntity;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
	public static BlockEntityType<ChoppingBlockEntity> CHOPPING_BLOCK;
	public static BlockEntityType<FirewoodPileBlockEntity> FIREWOOD_PILE;
	public static BlockEntityType<FirewoodRackBlockEntity> FIREWOOD_RACK;
	public static BlockEntityType<FirewoodStoveBlockEntity> FIREWOOD_STOVE;

	private ModBlockEntities() {
	}

	public static void register() {
		CHOPPING_BLOCK = Registry.register(
				BuiltInRegistries.BLOCK_ENTITY_TYPE,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "chopping_block"),
				FabricBlockEntityTypeBuilder.create(ChoppingBlockEntity::new, ModBlocks.CHOPPING_BLOCK).build()
		);
		FIREWOOD_PILE = Registry.register(
				BuiltInRegistries.BLOCK_ENTITY_TYPE,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "firewood_pile"),
				FabricBlockEntityTypeBuilder.create(FirewoodPileBlockEntity::new, ModBlocks.FIREWOOD_PILE).build()
		);
		FIREWOOD_RACK = Registry.register(
				BuiltInRegistries.BLOCK_ENTITY_TYPE,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "firewood_rack"),
				FabricBlockEntityTypeBuilder.create(FirewoodRackBlockEntity::new, ModBlocks.FIREWOOD_RACK).build()
		);
		FIREWOOD_STOVE = Registry.register(
				BuiltInRegistries.BLOCK_ENTITY_TYPE,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "firewood_stove"),
				FabricBlockEntityTypeBuilder.create(FirewoodStoveBlockEntity::new, ModBlocks.FIREWOOD_STOVE).build()
		);
	}
}
