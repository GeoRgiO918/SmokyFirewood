package com.firewood.block;

import com.firewood.block.entity.FirewoodRackBlockEntity;
import com.firewood.firewood.FirewoodStackInBlockLimits;
import com.firewood.firewood.FirewoodStorageActions;
import com.firewood.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

import com.mojang.serialization.MapCodec;

import org.jetbrains.annotations.Nullable;

public class FirewoodRackBlock extends BaseEntityBlock {
	public static final MapCodec<FirewoodRackBlock> CODEC = BlockBehaviour.simpleCodec(FirewoodRackBlock::new);
	public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
	/** Occupied slot count; drives client re-render when hopper changes BE without block model change. */
	public static final IntegerProperty FILLED = IntegerProperty.create("filled", 0, FirewoodStackInBlockLimits.MAX_LOGS);

	public FirewoodRackBlock(BlockBehaviour.Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(FILLED, 0));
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
		builder.add(FACING, FILLED);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		return defaultBlockState().setValue(FACING, placementFacing(ctx));
	}

	/** Rack and pile: +90° from vanilla furnace-style facing (perpendicular to view). */
	public static Direction placementFacing(BlockPlaceContext ctx) {
		return ctx.getHorizontalDirection().getOpposite().getClockWise();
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
		return new FirewoodRackBlockEntity(pos, state);
	}

	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return null;
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		if (player.isShiftKeyDown()) {
			return shiftTakeFirewood(level, pos, state, player);
		}
		if (!ModItems.isFirewood(stack)) {
			return InteractionResult.PASS;
		}
		BlockEntity be = level.getBlockEntity(pos);
		if (!(be instanceof FirewoodRackBlockEntity rack)) {
			return InteractionResult.CONSUME;
		}
		int slot = findFirstEmptySlot(rack);
		if (slot < 0) {
			return InteractionResult.CONSUME;
		}
		if (!level.isClientSide()) {
			tryInsertFirewood(level, pos, player, rack, stack, slot, state);
		}
		return FirewoodStorageActions.handledResult(level);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		return player.isShiftKeyDown()
				? shiftTakeFirewood(level, pos, state, player)
				: InteractionResult.PASS;
	}

	public static InteractionResult shiftTakeFirewood(Level level, BlockPos pos, BlockState state, Player player) {
		BlockEntity be = level.getBlockEntity(pos);
		if (!(be instanceof FirewoodRackBlockEntity rack)) {
			return InteractionResult.PASS;
		}
		int slot = findLastFilledSlot(rack);
		if (slot < 0) {
			return InteractionResult.CONSUME;
		}
		ItemStack previewTaken = rack.getItem(slot);
		if (previewTaken.isEmpty() || !FirewoodStorageActions.canInsertIntoSelectedSlot(player, previewTaken)) {
			return InteractionResult.CONSUME;
		}
		if (level.isClientSide()) {
			rack.setItem(slot, ItemStack.EMPTY);
		} else {
			ItemStack inSlot = rack.getItem(slot);
			ItemStack taken = inSlot.copy();
			rack.setItem(slot, ItemStack.EMPTY);
			rack.markDirtyAndSync();
			FirewoodStorageActions.insertIntoSelectedSlot(player, taken);
			FirewoodStorageActions.playSound(level, pos, SoundEvents.WOOD_HIT, 0.5f, 1.05f);
			level.gameEvent(GameEvent.ITEM_INTERACT_FINISH, pos, GameEvent.Context.of(player));
		}
		return FirewoodStorageActions.handledResult(level);
	}

	private static int findFirstEmptySlot(FirewoodRackBlockEntity rack) {
		for (int i = 0; i < FirewoodRackBlockEntity.SLOT_COUNT; i++) {
			if (rack.getItem(i).isEmpty()) {
				return i;
			}
		}
		return -1;
	}

	private static int findLastFilledSlot(FirewoodRackBlockEntity rack) {
		for (int i = FirewoodRackBlockEntity.SLOT_COUNT - 1; i >= 0; i--) {
			if (!rack.getItem(i).isEmpty()) {
				return i;
			}
		}
		return -1;
	}

	private static void tryInsertFirewood(Level level, BlockPos pos, Player player, FirewoodRackBlockEntity rack, ItemStack incoming, int slot, BlockState state) {
		ItemStack existing = rack.getItem(slot);
		if (!existing.isEmpty()) {
			return;
		}
		Item statItem = incoming.getItem();
		ItemStack placed = incoming.split(1);
		if (placed.isEmpty()) {
			return;
		}
		rack.setItem(slot, placed);
		player.awardStat(Stats.ITEM_USED.get(statItem));
		rack.markDirtyAndSync();
		FirewoodStorageActions.playSound(level, pos, SoundEvents.WOOD_STEP, 0.6f, 1.1f);
		level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(player));
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide()) {
			BlockEntity be = level.getBlockEntity(pos);
			if (be instanceof FirewoodRackBlockEntity rack) {
				Containers.dropContents(level, pos, rack);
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
		if (be instanceof FirewoodRackBlockEntity rack) {
			double fullness = 0.0;
			for (ItemStack stack : rack.getItems()) {
				if (!stack.isEmpty()) {
					fullness += 1.0;
				}
			}
			return net.minecraft.util.Mth.floor(fullness / (double) FirewoodRackBlockEntity.SLOT_COUNT * 15.0);
		}
		return 0;
	}
}
