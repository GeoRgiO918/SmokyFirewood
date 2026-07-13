package com.firewood.block.entity;

import com.firewood.balance.FirewoodBalance;
import com.firewood.block.FirewoodStoveBlock;
import com.firewood.registry.ModBlockEntities;
import com.firewood.registry.ModItems;
import com.firewood.world.VentilationHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import java.util.Objects;
import java.util.Optional;

public class FirewoodStoveBlockEntity extends BlockEntity implements WorldlyContainer, ItemOwner {
	public static final int FUEL_SLOTS = FirewoodBalance.STOVE_FUEL_SLOTS;
	public static final int FOOD_SLOTS = 4;
	public static final int TOTAL_SLOTS = FUEL_SLOTS + FOOD_SLOTS;
	public static final int FOOD_SLOT_START = FUEL_SLOTS;

	private static final int[] SLOTS_FOR_UP = {6, 7, 8, 9};
	private static final int[] SLOTS_FOR_SIDES = {0, 1, 2, 3, 4, 5};
	private static final int[] SLOTS_FOR_DOWN = {6, 7, 8, 9};

	private final NonNullList<ItemStack> items = NonNullList.withSize(TOTAL_SLOTS, ItemStack.EMPTY);
	private final int[] cookingProgress = new int[FOOD_SLOTS];
	private final int[] cookingTimeRequired = new int[FOOD_SLOTS];

	private int litTime;
	private int litDuration;
	/** After shovel extinguish: do not auto-consume the next log until flint-and-steel ignite. */
	private boolean pausedUntilIgnite;

	public FirewoodStoveBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.FIREWOOD_STOVE, pos, state);
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, FirewoodStoveBlockEntity stove) {
		if (level.isClientSide()) {
			return;
		}
		ServerLevel serverLevel = (ServerLevel) level;
		boolean wasLit = state.getValue(FirewoodStoveBlock.LIT);
		stove.burnTick();
		if (stove.isBurning()) {
			stove.cookTick(serverLevel);
		}
		boolean isLit = stove.isBurning();
		int filled = stove.countFirewood();
		BlockState next = state;
		if (wasLit != isLit) {
			next = next.setValue(FirewoodStoveBlock.LIT, isLit);
		}
		if (next.getValue(FirewoodStoveBlock.FILLED) != filled) {
			next = next.setValue(FirewoodStoveBlock.FILLED, filled);
		}
		int food = stove.countFood();
		if (next.getValue(FirewoodStoveBlock.FOOD) != food) {
			next = next.setValue(FirewoodStoveBlock.FOOD, food);
		}
		if (next != state) {
			level.setBlock(pos, next, Block.UPDATE_ALL);
		}
		if (isLit) {
			com.firewood.world.BurnerEffects.applySmokeAndHazard(serverLevel, pos, pos.above(), true);
		}
	}

	public static void clientTick(Level level, BlockPos pos, BlockState state, FirewoodStoveBlockEntity stove) {
		if (!state.getValue(FirewoodStoveBlock.LIT)) {
			return;
		}
		if (VentilationHelper.hasSmokeConnection(level, pos, pos.above())) {
			return;
		}
		RandomSource random = level.getRandom();
		if (random.nextFloat() >= 0.11f) {
			return;
		}
		int particleCount = random.nextInt(2) + 2;
		for (int i = 0; i < particleCount; i++) {
			CampfireBlock.makeParticles(level, pos, false, true);
		}
	}

	public boolean isBurning() {
		return litTime > 0;
	}

	public int getLitTime() {
		return litTime;
	}

	public void ignite() {
		if (countFirewood() <= 0) {
			return;
		}
		pausedUntilIgnite = false;
		if (litTime <= 0) {
			litTime = 1;
		}
		setChanged();
	}

	public void extinguish() {
		litTime = 0;
		litDuration = 0;
		pausedUntilIgnite = true;
		setChanged();
	}

	private void burnTick() {
		if (pausedUntilIgnite) {
			return;
		}
		if (litTime > 0) {
			litTime--;
		}
		if (litTime > 0) {
			return;
		}
		if (consumeOneFirewood()) {
			litDuration = FirewoodBalance.FIREWOOD_FUEL_TICKS;
			litTime = litDuration;
			setChanged();
		}
	}

	private boolean consumeOneFirewood() {
		for (int slot = 0; slot < FUEL_SLOTS; slot++) {
			ItemStack stack = items.get(slot);
			if (stack.isEmpty()) {
				continue;
			}
			stack.shrink(1);
			if (stack.isEmpty()) {
				items.set(slot, ItemStack.EMPTY);
			}
			setChanged();
			return true;
		}
		return false;
	}

	private void cookTick(ServerLevel level) {
		BlockState state = getBlockState();
		boolean changed = false;
		for (int i = 0; i < FOOD_SLOTS; i++) {
			int slot = FOOD_SLOT_START + i;
			ItemStack stack = items.get(slot);
			if (stack.isEmpty()) {
				if (cookingProgress[i] != 0 || cookingTimeRequired[i] != 0) {
					cookingProgress[i] = 0;
					cookingTimeRequired[i] = 0;
					changed = true;
				}
				continue;
			}
			Optional<RecipeHolder<CampfireCookingRecipe>> recipe = findCampfireRecipe(level, stack);
			if (recipe.isEmpty()) {
				if (cookingProgress[i] != 0 || cookingTimeRequired[i] != 0) {
					cookingProgress[i] = 0;
					cookingTimeRequired[i] = 0;
					changed = true;
				}
				continue;
			}
			if (cookingTimeRequired[i] <= 0) {
				cookingTimeRequired[i] = requiredCookTime(recipe.get().value());
				cookingProgress[i] = 0;
				changed = true;
			}
			cookingProgress[i]++;
			if (cookingProgress[i] >= cookingTimeRequired[i]) {
				ItemStack result = recipe.get().value().assemble(new SingleRecipeInput(stack));
				popCookedItem(level, state, i, result);
				changed = true;
				continue;
			}
			changed = true;
		}
		if (changed) {
			setChanged();
		}
	}

	private static int requiredCookTime(CampfireCookingRecipe recipe) {
		return Math.max(1, recipe.cookingTime() / FirewoodBalance.STOVE_COOK_TIME_DIVISOR);
	}

	private void popCookedItem(ServerLevel level, BlockState state, int foodIndex, ItemStack result) {
		int slot = FOOD_SLOT_START + foodIndex;
		items.set(slot, ItemStack.EMPTY);
		cookingProgress[foodIndex] = 0;
		cookingTimeRequired[foodIndex] = 0;

		Direction facing = state.getValue(FirewoodStoveBlock.FACING);
		float[] offset = FOOD_POP_OFFSETS[foodIndex % FOOD_POP_OFFSETS.length];
		double x = worldPosition.getX() + 0.5 + offset[0] + facing.getStepX() * 0.08;
		double y = worldPosition.getY() + 1.0;
		double z = worldPosition.getZ() + 0.5 + offset[1] + facing.getStepZ() * 0.08;

		ItemEntity entity = new ItemEntity(level, x, y, z, result);
		entity.setDeltaMovement(
				level.getRandom().nextGaussian() * 0.007 + facing.getStepX() * 0.02,
				0.05,
				level.getRandom().nextGaussian() * 0.007 + facing.getStepZ() * 0.02
		);
		level.addFreshEntity(entity);
		level.playSound(null, x, y, z, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.2f, Mth.randomBetween(level.getRandom(), 0.9f, 1.0f));

		BlockState current = getBlockState();
		int food = countFood();
		if (current.getValue(FirewoodStoveBlock.FOOD) != food) {
			current = current.setValue(FirewoodStoveBlock.FOOD, food);
			level.setBlock(worldPosition, current, Block.UPDATE_ALL);
		}
		level.sendBlockUpdated(worldPosition, current, current, Block.UPDATE_ALL);
	}

	private static final float[][] FOOD_POP_OFFSETS = {
			{-0.18f, -0.18f},
			{0.18f, -0.18f},
			{-0.18f, 0.18f},
			{0.18f, 0.18f},
	};

	public int countFirewood() {
		int count = 0;
		for (int slot = 0; slot < FUEL_SLOTS; slot++) {
			if (!items.get(slot).isEmpty()) {
				count++;
			}
		}
		return count;
	}

	public int countFood() {
		int count = 0;
		for (int slot = FOOD_SLOT_START; slot < TOTAL_SLOTS; slot++) {
			if (!items.get(slot).isEmpty()) {
				count++;
			}
		}
		return count;
	}

	public int findFirstEmptyFuelSlot() {
		for (int slot = 0; slot < FUEL_SLOTS; slot++) {
			if (items.get(slot).isEmpty()) {
				return slot;
			}
		}
		return -1;
	}

	public int findFirstEmptyFoodSlot() {
		for (int slot = FOOD_SLOT_START; slot < TOTAL_SLOTS; slot++) {
			if (items.get(slot).isEmpty()) {
				return slot;
			}
		}
		return -1;
	}

	public int findLastFilledFoodSlot() {
		for (int slot = TOTAL_SLOTS - 1; slot >= FOOD_SLOT_START; slot--) {
			if (!items.get(slot).isEmpty()) {
				return slot;
			}
		}
		return -1;
	}

	public static boolean isCampfireIngredient(Level level, ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		return findCampfireRecipe(level, stack).isPresent();
	}

	public static boolean isCookedOrNonIngredient(Level level, ItemStack stack) {
		return !stack.isEmpty() && findCampfireRecipe(level, stack).isEmpty();
	}

	private static Optional<RecipeHolder<CampfireCookingRecipe>> findCampfireRecipe(Level level, ItemStack stack) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return Optional.empty();
		}
		return serverLevel.recipeAccess().getRecipeFor(RecipeType.CAMPFIRE_COOKING, new SingleRecipeInput(stack), serverLevel);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items);
		output.putInt("LitTime", litTime);
		output.putInt("LitDuration", litDuration);
		output.putBoolean("PausedUntilIgnite", pausedUntilIgnite);
		for (int i = 0; i < FOOD_SLOTS; i++) {
			output.putInt("CookProgress" + i, cookingProgress[i]);
			output.putInt("CookTimeRequired" + i, cookingTimeRequired[i]);
		}
	}

	private void loadCookingProgress(ValueInput input) {
		for (int i = 0; i < FOOD_SLOTS; i++) {
			cookingProgress[i] = input.getIntOr("CookProgress" + i, 0);
			cookingTimeRequired[i] = input.getIntOr("CookTimeRequired" + i, 0);
		}
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		items.clear();
		ContainerHelper.loadAllItems(input, items);
		compactFuelSlotsTowardZero();
		litTime = input.getIntOr("LitTime", 0);
		litDuration = input.getIntOr("LitDuration", 0);
		pausedUntilIgnite = input.getBooleanOr("PausedUntilIgnite", false);
		loadCookingProgress(input);
	}

	/** Packs fuel stacks toward slot 0 so render order matches left-to-right fill (rack-style). */
	private void compactFuelSlotsTowardZero() {
		int write = 0;
		for (int read = 0; read < FUEL_SLOTS; read++) {
			ItemStack stack = items.get(read);
			if (stack.isEmpty()) {
				continue;
			}
			if (write != read) {
				items.set(write, stack);
				items.set(read, ItemStack.EMPTY);
			}
			write++;
		}
	}

	@Override
	public void setChanged() {
		if (level != null && !level.isClientSide()) {
			compactFuelSlotsTowardZero();
		}
		super.setChanged();
		syncToClients();
	}

	private void syncToClients() {
		Level currentLevel = this.level;
		if (currentLevel == null || currentLevel.isClientSide() || !(currentLevel instanceof ServerLevel serverLevel)) {
			return;
		}
		BlockState state = getBlockState();
		int filled = countFirewood();
		int food = countFood();
		if (state.hasProperty(FirewoodStoveBlock.FILLED) && state.getValue(FirewoodStoveBlock.FILLED) != filled) {
			BlockState withFilled = state.setValue(FirewoodStoveBlock.FILLED, filled);
			serverLevel.setBlock(worldPosition, withFilled, Block.UPDATE_ALL);
			state = withFilled;
		}
		if (state.hasProperty(FirewoodStoveBlock.FOOD) && state.getValue(FirewoodStoveBlock.FOOD) != food) {
			BlockState withFood = state.setValue(FirewoodStoveBlock.FOOD, food);
			serverLevel.setBlock(worldPosition, withFood, Block.UPDATE_ALL);
			state = withFood;
		}
		serverLevel.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_ALL);
		ClientboundBlockEntityDataPacket packet = getUpdatePacket();
		if (packet == null) {
			return;
		}
		ChunkPos chunkPos = ChunkPos.containing(worldPosition);
		for (ServerPlayer player : serverLevel.getChunkSource().chunkMap.getPlayers(chunkPos, true)) {
			player.connection.send(packet);
		}
	}

	@Override
	public int getContainerSize() {
		return TOTAL_SLOTS;
	}

	@Override
	public boolean isEmpty() {
		for (ItemStack stack : items) {
			if (!stack.isEmpty()) {
				return false;
			}
		}
		return true;
	}

	@Override
	public ItemStack getItem(int slot) {
		return items.get(slot);
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		ItemStack removed = ContainerHelper.removeItem(items, slot, amount);
		if (!removed.isEmpty()) {
			setChanged();
		}
		return removed;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		return ContainerHelper.takeItem(items, slot);
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		setItemNoUpdate(slot, stack);
		setChanged();
	}

	public void setItemNoUpdate(int slot, ItemStack stack) {
		items.set(slot, stack);
		if (!stack.isEmpty()) {
			stack.limitSize(getMaxStackSize());
		}
		if (slot >= FOOD_SLOT_START) {
			int foodIndex = slot - FOOD_SLOT_START;
			cookingProgress[foodIndex] = 0;
			cookingTimeRequired[foodIndex] = 0;
			if (!stack.isEmpty() && level instanceof ServerLevel serverLevel) {
				findCampfireRecipe(serverLevel, stack)
						.ifPresent(holder -> cookingTimeRequired[foodIndex] = requiredCookTime(holder.value()));
			}
		}
	}

	@Override
	public boolean stillValid(Player player) {
		return player.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) <= 64;
	}

	@Override
	public void clearContent() {
		items.clear();
		for (int i = 0; i < FOOD_SLOTS; i++) {
			cookingProgress[i] = 0;
			cookingTimeRequired[i] = 0;
		}
		setChanged();
	}

	@Override
	public int[] getSlotsForFace(Direction side) {
		return switch (side) {
			case UP -> SLOTS_FOR_UP;
			case DOWN -> SLOTS_FOR_DOWN;
			default -> SLOTS_FOR_SIDES;
		};
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction direction) {
		if (slot < FUEL_SLOTS) {
			return direction != Direction.UP && direction != Direction.DOWN && ModItems.isFirewood(stack);
		}
		if (slot >= FOOD_SLOT_START) {
			return direction == Direction.UP && level != null && isCampfireIngredient(level, stack);
		}
		return false;
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction direction) {
		if (slot < FUEL_SLOTS) {
			return false;
		}
		return direction == Direction.DOWN && level != null && isCookedOrNonIngredient(level, stack);
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		if (slot < FUEL_SLOTS) {
			return ModItems.isFirewood(stack);
		}
		return level != null && isCampfireIngredient(level, stack);
	}

	@Override
	public int getMaxStackSize() {
		return 1;
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return saveWithoutMetadata(registries);
	}

	@Override
	public Level level() {
		return Objects.requireNonNull(getLevel());
	}

	@Override
	public Vec3 position() {
		return Vec3.atCenterOf(worldPosition);
	}

	@Override
	public float getVisualRotationYInDegrees() {
		BlockState st = getBlockState();
		if (st.hasProperty(FirewoodStoveBlock.FACING)) {
			return st.getValue(FirewoodStoveBlock.FACING).toYRot();
		}
		return 0.0f;
	}
}
