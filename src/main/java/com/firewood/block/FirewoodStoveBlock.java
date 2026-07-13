package com.firewood.block;

import com.firewood.block.entity.FirewoodStoveBlockEntity;
import com.firewood.firewood.FirewoodStorageActions;
import com.firewood.registry.ModBlockEntities;
import com.firewood.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import com.mojang.serialization.MapCodec;

import org.jetbrains.annotations.Nullable;

public class FirewoodStoveBlock extends BaseEntityBlock {
	public static final MapCodec<FirewoodStoveBlock> CODEC = BlockBehaviour.simpleCodec(FirewoodStoveBlock::new);
	public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
	public static final BooleanProperty LIT = BlockStateProperties.LIT;
	public static final IntegerProperty FILLED = IntegerProperty.create("filled", 0, FirewoodStoveBlockEntity.FUEL_SLOTS);
	public static final IntegerProperty FOOD = IntegerProperty.create("food", 0, FirewoodStoveBlockEntity.FOOD_SLOTS);

	public FirewoodStoveBlock(BlockBehaviour.Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(LIT, false)
				.setValue(FILLED, 0)
				.setValue(FOOD, 0));
	}

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, LIT, FILLED, FOOD);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection());
	}

	@Override
	public BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	public BlockState mirror(BlockState state, Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new FirewoodStoveBlockEntity(pos, state);
	}

	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide()) {
			if (!state.getValue(LIT)) {
				return null;
			}
			return createTickerHelper(type, ModBlockEntities.FIREWOOD_STOVE, FirewoodStoveBlockEntity::clientTick);
		}
		return createTickerHelper(type, ModBlockEntities.FIREWOOD_STOVE, FirewoodStoveBlockEntity::serverTick);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		if (player.isShiftKeyDown()) {
			return InteractionResult.PASS;
		}
		BlockEntity be = level.getBlockEntity(pos);
		if (!(be instanceof FirewoodStoveBlockEntity stove)) {
			return InteractionResult.PASS;
		}

		if (stack.is(Items.FLINT_AND_STEEL) || stack.is(Items.FIRE_CHARGE)) {
			return tryIgnite(level, pos, state, player, hand, stack, stove);
		}
		if (stack.getItem() instanceof ShovelItem) {
			return tryExtinguish(level, pos, state, player, hand, stack, stove);
		}
		if (ModItems.isFirewood(stack)) {
			return tryInsertFirewood(level, pos, player, stack, stove);
		}
		if (hitResult.getDirection() == Direction.UP && (level.isClientSide() || FirewoodStoveBlockEntity.isCampfireIngredient(level, stack))) {
			return tryInsertFood(level, pos, player, stack, stove);
		}
		return InteractionResult.PASS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (player.isShiftKeyDown() || hitResult.getDirection() != Direction.UP) {
			return InteractionResult.PASS;
		}
		BlockEntity be = level.getBlockEntity(pos);
		if (!(be instanceof FirewoodStoveBlockEntity stove)) {
			return InteractionResult.PASS;
		}
		int slot = stove.findLastFilledFoodSlot();
		if (slot < 0) {
			return InteractionResult.CONSUME;
		}
		ItemStack inSlot = stove.getItem(slot);
		if (inSlot.isEmpty() || !FirewoodStorageActions.canInsertIntoSelectedSlot(player, inSlot)) {
			return InteractionResult.CONSUME;
		}
		if (level.isClientSide()) {
			stove.setItem(slot, ItemStack.EMPTY);
		} else {
			ItemStack taken = inSlot.copy();
			stove.setItem(slot, ItemStack.EMPTY);
			FirewoodStorageActions.insertIntoSelectedSlot(player, taken);
			FirewoodStorageActions.playSound(level, pos, SoundEvents.ITEM_PICKUP, 0.5f, 1.0f);
			level.gameEvent(GameEvent.ITEM_INTERACT_FINISH, pos, GameEvent.Context.of(player));
		}
		return FirewoodStorageActions.handledResult(level);
	}

	private static InteractionResult tryIgnite(Level level, BlockPos pos, BlockState state, Player player, InteractionHand hand, ItemStack stack, FirewoodStoveBlockEntity stove) {
		if (state.getValue(LIT) || stove.countFirewood() <= 0) {
			return InteractionResult.CONSUME;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		stove.ignite();
		level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_ALL);
		level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0f, level.getRandom().nextFloat() * 0.4f + 0.8f);
		if (!player.isCreative()) {
			if (stack.is(Items.FIRE_CHARGE)) {
				stack.shrink(1);
			} else if (stack.is(Items.FLINT_AND_STEEL)) {
				stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
			}
		}
		level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
		return InteractionResult.CONSUME;
	}

	private static InteractionResult tryExtinguish(Level level, BlockPos pos, BlockState state, Player player, InteractionHand hand, ItemStack stack, FirewoodStoveBlockEntity stove) {
		if (!state.getValue(LIT)) {
			return InteractionResult.PASS;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		stove.extinguish();
		level.setBlock(pos, state.setValue(LIT, false), Block.UPDATE_ALL);
		level.playSound(null, pos, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 0.7f, 1.6f);
		if (!player.isCreative()) {
			stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
		}
		level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
		return InteractionResult.CONSUME;
	}

	private static InteractionResult tryInsertFirewood(Level level, BlockPos pos, Player player, ItemStack incoming, FirewoodStoveBlockEntity stove) {
		int slot = stove.findFirstEmptyFuelSlot();
		if (slot < 0) {
			return InteractionResult.CONSUME;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		Item statItem = incoming.getItem();
		ItemStack placed = incoming.split(1);
		if (placed.isEmpty()) {
			return InteractionResult.CONSUME;
		}
		stove.setItem(slot, placed);
		player.awardStat(Stats.ITEM_USED.get(statItem));
		FirewoodStorageActions.playSound(level, pos, SoundEvents.WOOD_STEP, 0.6f, 1.1f);
		level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(player));
		return FirewoodStorageActions.handledResult(level);
	}

	private static InteractionResult tryInsertFood(Level level, BlockPos pos, Player player, ItemStack incoming, FirewoodStoveBlockEntity stove) {
		int slot = stove.findFirstEmptyFoodSlot();
		if (slot < 0) {
			return InteractionResult.CONSUME;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		Item statItem = incoming.getItem();
		ItemStack placed = incoming.split(1);
		if (placed.isEmpty()) {
			return InteractionResult.CONSUME;
		}
		stove.setItem(slot, placed);
		player.awardStat(Stats.ITEM_USED.get(statItem));
		FirewoodStorageActions.playSound(level, pos, SoundEvents.WOOD_HIT, 0.5f, 1.0f);
		level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(player));
		return FirewoodStorageActions.handledResult(level);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (!state.getValue(LIT)) {
			return;
		}
		if (random.nextInt(10) == 0) {
			level.playLocalSound(
					pos.getX() + 0.5,
					pos.getY() + 0.5,
					pos.getZ() + 0.5,
					SoundEvents.CAMPFIRE_CRACKLE,
					SoundSource.BLOCKS,
					0.5f + random.nextFloat(),
					random.nextFloat() * 0.7f + 0.6f,
					false
			);
		}
		if (random.nextInt(5) == 0) {
			for (int i = 0; i < random.nextInt(1) + 1; i++) {
				level.addParticle(
						ParticleTypes.LAVA,
						pos.getX() + 0.5,
						pos.getY() + 0.5,
						pos.getZ() + 0.5,
						(random.nextFloat() - 0.5) * 0.5,
						random.nextFloat() * 0.5,
						(random.nextFloat() - 0.5) * 0.5
				);
			}
		}
		Vec3 fireCenter = Vec3.atBottomCenterOf(pos).add(0.0, 0.55, 0.0);
		for (int i = 0; i < 2; i++) {
			level.addParticle(
					ParticleTypes.FLAME,
					fireCenter.x + (random.nextDouble() - 0.5) * 0.35,
					fireCenter.y + random.nextDouble() * 0.15,
					fireCenter.z + (random.nextDouble() - 0.5) * 0.35,
					0.0,
					0.005,
					0.0
			);
		}
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide()) {
			BlockEntity be = level.getBlockEntity(pos);
			if (be instanceof FirewoodStoveBlockEntity stove) {
				Containers.dropContents(level, pos, stove);
			}
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	@Override
	protected void affectNeighborsAfterRemoval(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, boolean movedByPiston) {
		Containers.updateNeighboursAfterDestroy(state, level, pos);
	}

	@Override
	public boolean hasAnalogOutputSignal(BlockState state) {
		return true;
	}

	@Override
	protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
		BlockEntity be = level.getBlockEntity(pos);
		if (be instanceof FirewoodStoveBlockEntity stove) {
			return net.minecraft.util.Mth.floor(stove.countFirewood() / (double) FirewoodStoveBlockEntity.FUEL_SLOTS * 15.0);
		}
		return 0;
	}
}
