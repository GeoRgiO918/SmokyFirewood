package com.firewood;

import com.firewood.balance.FirewoodBalance;
import com.firewood.event.FirewoodInteractionEvents;
import com.firewood.world.BurnerEffects;
import com.firewood.world.HiveSmokerHelper;
import com.firewood.network.FirewoodNetworking;
import com.firewood.registry.ModBlockEntities;
import com.firewood.registry.ModBlocks;
import com.firewood.registry.ModEffects;
import com.firewood.registry.ModItems;
import com.firewood.registry.ModParticles;
import com.firewood.registry.ModPotions;
import com.firewood.registry.ModRecipes;
import com.firewood.registry.ModSounds;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.registry.CompostableRegistry;
import net.fabricmc.fabric.api.registry.FuelValueEvents;
import net.fabricmc.fabric.api.registry.FabricPotionBrewingBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Firewood implements ModInitializer {
	public static final String MOD_ID = "firewood";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModBlocks.register();
		ModItems.register();
		ModEffects.register();
		ModPotions.register();
		ModRecipes.register();
		ModSounds.register();
		ModParticles.register();
		ModBlockEntities.register();

		FirewoodNetworking.registerPayloadTypes();
		FirewoodNetworking.registerServer();

		FuelValueEvents.BUILD.register((builder, context) -> {
			for (var firewoodItem : ModItems.allFirewoodItems()) {
				builder.add(firewoodItem, FirewoodBalance.FIREWOOD_FUEL_TICKS);
			}
			builder.add(ModItems.WOOD_CHIPS, FirewoodBalance.WOOD_CHIPS_FUEL_TICKS);
			builder.add(ModItems.WOOD_CHIPS_BLOCK, FirewoodBalance.WOOD_CHIPS_BLOCK_FUEL_TICKS);
		});

		CompostableRegistry.INSTANCE.add(ModItems.WOOD_CHIPS, 0.35f);

		FabricPotionBrewingBuilder.BUILD.register(builder -> {
			builder.addMix(Potions.AWKWARD, ModItems.WOOD_CHIPS, ModPotions.SMOKE);
			builder.addMix(ModPotions.SMOKE, Items.WITHER_ROSE, ModPotions.CARBON_MONOXIDE);
		});

		registerCreativeTabEntries();

		FirewoodInteractionEvents.register();

		ServerTickEvents.END_LEVEL_TICK.register(BurnerEffects::flushCapSmokeEmissions);

		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			if (level instanceof ServerLevel serverLevel) {
				HiveSmokerHelper.tickSmokeParticles(serverLevel);
			}
		});

		LOGGER.info("Firewood initialized");
	}

	private static void registerCreativeTabEntries() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(output -> {
			output.insertAfter(Items.OAK_LOG, ModItems.allFirewoodItems().toArray(Item[]::new));
		});

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(output -> {
			output.insertAfter(
					Items.BRICKS,
					ModItems.WOOD_CHIPS_BLOCK,
					ModItems.CHIMNEY,
					ModItems.CHIMNEY_CAP,
					ModItems.METAL_SMOKE_PIPE,
					ModItems.METAL_CHIMNEY_CAP
			);
		});

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(output -> {
			output.insertAfter(Items.CAMPFIRE, ModItems.FIREWOOD_STOVE);
			output.insertAfter(Items.STONECUTTER, ModItems.CHOPPING_BLOCK);
			output.insertAfter(Items.COMPOSTER, ModItems.FIREWOOD_RACK);
		});

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(output -> {
			output.insertAfter(
					Items.CLAY_BALL,
					ModItems.WOOD_CHIPS,
					ModItems.SILICA_DUST,
					ModItems.UNFIRED_FURNACE_BRICK,
					ModItems.FIRED_FURNACE_BRICK
			);
		});

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(output -> {
			output.insertAfter(Items.COOKED_COD, ModItems.SMOKED_COD, ModItems.SMOKED_SALMON);
			output.insertAfter(Items.ROTTEN_FLESH, ModItems.SMOKED_FLESH);
		});

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output -> {
			output.insertAfter(Items.IRON_AXE, ModItems.SPLITTING_AXE);
			output.insertAfter(Items.FLINT_AND_STEEL, ModItems.COPPER_BEE_SMOKER);
		});
	}
}
