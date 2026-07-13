package com.firewood.registry;

import com.firewood.Firewood;
import com.firewood.item.CopperBeeSmokerItem;
import com.firewood.firewood.FirewoodStackHelper;
import com.firewood.firewood.FirewoodType;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public final class ModItems {
	public static final TagKey<Item> FIREWOOD_TAG = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "firewood"));
	public static final TagKey<Item> STRIPPED_FIREWOOD_TAG = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "stripped_firewood"));

	public static Item FIREWOOD;
	public static Item SPRUCE_FIREWOOD;
	public static Item BIRCH_FIREWOOD;
	public static Item JUNGLE_FIREWOOD;
	public static Item ACACIA_FIREWOOD;
	public static Item DARK_OAK_FIREWOOD;
	public static Item MANGROVE_FIREWOOD;
	public static Item CHERRY_FIREWOOD;
	public static Item PALE_OAK_FIREWOOD;

	public static Item STRIPPED_OAK_FIREWOOD;
	public static Item STRIPPED_SPRUCE_FIREWOOD;
	public static Item STRIPPED_BIRCH_FIREWOOD;
	public static Item STRIPPED_JUNGLE_FIREWOOD;
	public static Item STRIPPED_ACACIA_FIREWOOD;
	public static Item STRIPPED_DARK_OAK_FIREWOOD;
	public static Item STRIPPED_MANGROVE_FIREWOOD;
	public static Item STRIPPED_CHERRY_FIREWOOD;
	public static Item STRIPPED_PALE_OAK_FIREWOOD;

	public static Item WOOD_CHIPS;
	public static Item WOOD_CHIPS_BLOCK;
	public static Item SILICA_DUST;
	public static Item UNFIRED_FURNACE_BRICK;
	public static Item FIRED_FURNACE_BRICK;
	public static Item SMOKED_COD;
	public static Item SMOKED_SALMON;
	public static Item SMOKED_FLESH;
	public static Item SPLITTING_AXE;
	public static Item CHOPPING_BLOCK;
	public static Item CHIMNEY;
	public static Item CHIMNEY_CAP;
	public static Item METAL_SMOKE_PIPE;
	public static Item METAL_CHIMNEY_CAP;
	public static Item FIREWOOD_RACK;
	public static Item FIREWOOD_STOVE;
	public static Item COPPER_BEE_SMOKER;

	private static final List<Item> ALL_FIREWOOD_ITEMS = new ArrayList<>();
	private static final List<Item> STRIPPED_FIREWOOD_ITEMS = new ArrayList<>();
	private static final EnumMap<FirewoodType, Item> FIREWOOD_BY_TYPE = new EnumMap<>(FirewoodType.class);
	private static final EnumMap<FirewoodType, Item> STRIPPED_FIREWOOD_BY_TYPE = new EnumMap<>(FirewoodType.class);
	private static final Map<Item, FirewoodVariant> FIREWOOD_VARIANTS = new IdentityHashMap<>();

	private record FirewoodVariant(FirewoodType type, boolean stripped) {
	}

	private ModItems() {
	}

	public static void register() {
		ALL_FIREWOOD_ITEMS.clear();
		STRIPPED_FIREWOOD_ITEMS.clear();
		FIREWOOD_BY_TYPE.clear();
		STRIPPED_FIREWOOD_BY_TYPE.clear();
		FIREWOOD_VARIANTS.clear();

		FIREWOOD = registerFirewood("firewood", FirewoodType.OAK, false);
		SPRUCE_FIREWOOD = registerFirewood("spruce_firewood", FirewoodType.SPRUCE, false);
		BIRCH_FIREWOOD = registerFirewood("birch_firewood", FirewoodType.BIRCH, false);
		JUNGLE_FIREWOOD = registerFirewood("jungle_firewood", FirewoodType.JUNGLE, false);
		ACACIA_FIREWOOD = registerFirewood("acacia_firewood", FirewoodType.ACACIA, false);
		DARK_OAK_FIREWOOD = registerFirewood("dark_oak_firewood", FirewoodType.DARK_OAK, false);
		MANGROVE_FIREWOOD = registerFirewood("mangrove_firewood", FirewoodType.MANGROVE, false);
		CHERRY_FIREWOOD = registerFirewood("cherry_firewood", FirewoodType.CHERRY, false);
		PALE_OAK_FIREWOOD = registerFirewood("pale_oak_firewood", FirewoodType.PALE_OAK, false);

		STRIPPED_OAK_FIREWOOD = registerFirewood("stripped_oak_firewood", FirewoodType.OAK, true);
		STRIPPED_SPRUCE_FIREWOOD = registerFirewood("stripped_spruce_firewood", FirewoodType.SPRUCE, true);
		STRIPPED_BIRCH_FIREWOOD = registerFirewood("stripped_birch_firewood", FirewoodType.BIRCH, true);
		STRIPPED_JUNGLE_FIREWOOD = registerFirewood("stripped_jungle_firewood", FirewoodType.JUNGLE, true);
		STRIPPED_ACACIA_FIREWOOD = registerFirewood("stripped_acacia_firewood", FirewoodType.ACACIA, true);
		STRIPPED_DARK_OAK_FIREWOOD = registerFirewood("stripped_dark_oak_firewood", FirewoodType.DARK_OAK, true);
		STRIPPED_MANGROVE_FIREWOOD = registerFirewood("stripped_mangrove_firewood", FirewoodType.MANGROVE, true);
		STRIPPED_CHERRY_FIREWOOD = registerFirewood("stripped_cherry_firewood", FirewoodType.CHERRY, true);
		STRIPPED_PALE_OAK_FIREWOOD = registerFirewood("stripped_pale_oak_firewood", FirewoodType.PALE_OAK, true);

		ResourceKey<Item> woodChipsKey = ResourceKey.create(
				Registries.ITEM,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "wood_chips")
		);
		WOOD_CHIPS = Registry.register(
				BuiltInRegistries.ITEM,
				woodChipsKey,
				new Item(new Item.Properties().setId(woodChipsKey))
		);

		ResourceKey<Item> woodChipsBlockKey = ResourceKey.create(
				Registries.ITEM,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "wood_chips_block")
		);
		WOOD_CHIPS_BLOCK = Registry.register(
				BuiltInRegistries.ITEM,
				woodChipsBlockKey,
				new BlockItem(ModBlocks.WOOD_CHIPS_BLOCK, new Item.Properties().setId(woodChipsBlockKey))
		);

		ResourceKey<Item> silicaDustKey = ResourceKey.create(
				Registries.ITEM,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "silica_dust")
		);
		SILICA_DUST = Registry.register(
				BuiltInRegistries.ITEM,
				silicaDustKey,
				new Item(new Item.Properties().setId(silicaDustKey))
		);

		ResourceKey<Item> unfiredFurnaceBrickKey = ResourceKey.create(
				Registries.ITEM,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "unfired_furnace_brick")
		);
		UNFIRED_FURNACE_BRICK = Registry.register(
				BuiltInRegistries.ITEM,
				unfiredFurnaceBrickKey,
				new Item(new Item.Properties().setId(unfiredFurnaceBrickKey))
		);

		ResourceKey<Item> firedFurnaceBrickKey = ResourceKey.create(
				Registries.ITEM,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "fired_furnace_brick")
		);
		FIRED_FURNACE_BRICK = Registry.register(
				BuiltInRegistries.ITEM,
				firedFurnaceBrickKey,
				new Item(new Item.Properties().setId(firedFurnaceBrickKey))
		);

		ResourceKey<Item> smokedCodKey = ResourceKey.create(
				Registries.ITEM,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "smoked_cod")
		);
		SMOKED_COD = Registry.register(
				BuiltInRegistries.ITEM,
				smokedCodKey,
				new Item(new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder()
						.nutrition(6)
						.saturationModifier(0.6f)
						.build()).setId(smokedCodKey))
		);

		ResourceKey<Item> smokedSalmonKey = ResourceKey.create(
				Registries.ITEM,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "smoked_salmon")
		);
		SMOKED_SALMON = Registry.register(
				BuiltInRegistries.ITEM,
				smokedSalmonKey,
				new Item(new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder()
						.nutrition(8)
						.saturationModifier(0.8f)
						.build()).setId(smokedSalmonKey))
		);

		ResourceKey<Item> smokedFleshKey = ResourceKey.create(
				Registries.ITEM,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "smoked_flesh")
		);
		Consumable smokedFleshConsumable = Consumables.defaultFood()
				.onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.HUNGER, 600, 0), 0.2F))
				.build();
		SMOKED_FLESH = Registry.register(
				BuiltInRegistries.ITEM,
				smokedFleshKey,
				new Item(new Item.Properties().food(Foods.ROTTEN_FLESH, smokedFleshConsumable).setId(smokedFleshKey))
		);

		ResourceKey<Item> splittingAxeKey = ResourceKey.create(
				Registries.ITEM,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "splitting_axe")
		);
		SPLITTING_AXE = Registry.register(
				BuiltInRegistries.ITEM,
				splittingAxeKey,
				new AxeItem(ToolMaterial.IRON, 6.0f, -3.1f, new Item.Properties().durability(480).setId(splittingAxeKey))
		);

		ResourceKey<Item> choppingBlockKey = ResourceKey.create(
				Registries.ITEM,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "chopping_block")
		);
		CHOPPING_BLOCK = Registry.register(
				BuiltInRegistries.ITEM,
				choppingBlockKey,
				new BlockItem(ModBlocks.CHOPPING_BLOCK, new Item.Properties().setId(choppingBlockKey))
		);

		ResourceKey<Item> chimneyKey = ResourceKey.create(
				Registries.ITEM,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "chimney")
		);
		CHIMNEY = Registry.register(
				BuiltInRegistries.ITEM,
				chimneyKey,
				new BlockItem(ModBlocks.CHIMNEY, new Item.Properties().setId(chimneyKey))
		);

		ResourceKey<Item> chimneyCapKey = ResourceKey.create(
				Registries.ITEM,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "chimney_cap")
		);
		CHIMNEY_CAP = Registry.register(
				BuiltInRegistries.ITEM,
				chimneyCapKey,
				new BlockItem(ModBlocks.CHIMNEY_CAP, new Item.Properties().setId(chimneyCapKey))
		);

		ResourceKey<Item> metalPipeKey = ResourceKey.create(
				Registries.ITEM,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "metal_smoke_pipe")
		);
		METAL_SMOKE_PIPE = Registry.register(
				BuiltInRegistries.ITEM,
				metalPipeKey,
				new BlockItem(ModBlocks.METAL_SMOKE_PIPE, new Item.Properties().setId(metalPipeKey))
		);

		ResourceKey<Item> metalCapKey = ResourceKey.create(
				Registries.ITEM,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "metal_chimney_cap")
		);
		METAL_CHIMNEY_CAP = Registry.register(
				BuiltInRegistries.ITEM,
				metalCapKey,
				new BlockItem(ModBlocks.METAL_CHIMNEY_CAP, new Item.Properties().setId(metalCapKey))
		);

		ResourceKey<Item> firewoodRackKey = ResourceKey.create(
				Registries.ITEM,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "firewood_rack")
		);
		FIREWOOD_RACK = Registry.register(
				BuiltInRegistries.ITEM,
				firewoodRackKey,
				new BlockItem(ModBlocks.FIREWOOD_RACK, new Item.Properties().setId(firewoodRackKey))
		);

		ResourceKey<Item> firewoodStoveKey = ResourceKey.create(
				Registries.ITEM,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "firewood_stove")
		);
		FIREWOOD_STOVE = Registry.register(
				BuiltInRegistries.ITEM,
				firewoodStoveKey,
				new BlockItem(ModBlocks.FIREWOOD_STOVE, new Item.Properties().setId(firewoodStoveKey))
		);

		ResourceKey<Item> copperBeeSmokerKey = ResourceKey.create(
				Registries.ITEM,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "copper_bee_smoker")
		);
		COPPER_BEE_SMOKER = Registry.register(
				BuiltInRegistries.ITEM,
				copperBeeSmokerKey,
				new CopperBeeSmokerItem(new Item.Properties().durability(64).setId(copperBeeSmokerKey))
		);
	}

	private static Item registerFirewood(String path, FirewoodType type, boolean stripped) {
		ResourceKey<Item> key = ResourceKey.create(
				Registries.ITEM,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, path)
		);
		Item item = Registry.register(
				BuiltInRegistries.ITEM,
				key,
				new BlockItem(ModBlocks.FIREWOOD_PILE, new Item.Properties().setId(key))
		);
		ALL_FIREWOOD_ITEMS.add(item);
		FIREWOOD_VARIANTS.put(item, new FirewoodVariant(type, stripped));
		if (stripped) {
			STRIPPED_FIREWOOD_ITEMS.add(item);
			STRIPPED_FIREWOOD_BY_TYPE.put(type, item);
		} else {
			FIREWOOD_BY_TYPE.put(type, item);
		}
		return item;
	}

	public static List<Item> allFirewoodItems() {
		return List.copyOf(ALL_FIREWOOD_ITEMS);
	}

	public static List<Item> strippedFirewoodItems() {
		return List.copyOf(STRIPPED_FIREWOOD_ITEMS);
	}

	public static List<Item> ingredientItemsForCreativeTab() {
		return List.of(
				WOOD_CHIPS,
				SILICA_DUST,
				UNFIRED_FURNACE_BRICK,
				FIRED_FURNACE_BRICK
		);
	}

	public static List<Item> foodItemsForCreativeTab() {
		return List.of(SMOKED_COD, SMOKED_SALMON, SMOKED_FLESH);
	}

	public static List<Item> toolItemsForCreativeTab() {
		return List.of(SPLITTING_AXE, COPPER_BEE_SMOKER);
	}

	public static boolean isFirewood(ItemStack stack) {
		return FIREWOOD_VARIANTS.containsKey(stack.getItem()) || stack.is(FIREWOOD_TAG);
	}

	/** True if the stack is one of the stripped-log firewood item variants (same block as plain firewood). */
	public static boolean isStrippedFirewood(ItemStack stack) {
		FirewoodVariant variant = FIREWOOD_VARIANTS.get(stack.getItem());
		return (variant != null && variant.stripped()) || stack.is(STRIPPED_FIREWOOD_TAG);
	}

	public static FirewoodType getFirewoodType(ItemStack stack) {
		FirewoodVariant variant = FIREWOOD_VARIANTS.get(stack.getItem());
		return variant != null ? variant.type() : FirewoodType.OAK;
	}

	/** Bark-on firewood item for the wood type (not stripped). */
	public static Item getFirewoodItem(FirewoodType type) {
		return FIREWOOD_BY_TYPE.getOrDefault(type, FIREWOOD);
	}

	public static Item getFirewoodItem(FirewoodType type, boolean stripped) {
		return stripped
				? STRIPPED_FIREWOOD_BY_TYPE.getOrDefault(type, STRIPPED_OAK_FIREWOOD)
				: FIREWOOD_BY_TYPE.getOrDefault(type, FIREWOOD);
	}

	public static Item getFirewoodForLog(BlockState state) {
		return getFirewoodItem(firewoodTypeFromLogState(state), FirewoodStackHelper.isStrippedLog(state));
	}

	private static FirewoodType firewoodTypeFromLogState(BlockState state) {
		if (state.is(BlockTags.SPRUCE_LOGS)) return FirewoodType.SPRUCE;
		if (state.is(BlockTags.BIRCH_LOGS)) return FirewoodType.BIRCH;
		if (state.is(BlockTags.JUNGLE_LOGS)) return FirewoodType.JUNGLE;
		if (state.is(BlockTags.ACACIA_LOGS)) return FirewoodType.ACACIA;
		if (state.is(BlockTags.DARK_OAK_LOGS)) return FirewoodType.DARK_OAK;
		if (state.is(BlockTags.MANGROVE_LOGS)) return FirewoodType.MANGROVE;
		if (state.is(BlockTags.CHERRY_LOGS)) return FirewoodType.CHERRY;
		if (state.is(BlockTags.PALE_OAK_LOGS)) return FirewoodType.PALE_OAK;
		return FirewoodType.OAK;
	}
}
