package com.firewood.block;

import com.firewood.block.entity.ChoppingBlockEntity;
import com.firewood.firewood.FirewoodStorageActions;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jetbrains.annotations.Nullable;

public final class ChoppingBlock extends BaseEntityBlock {
	public static final MapCodec<ChoppingBlock> CODEC = BlockBehaviour.simpleCodec(ChoppingBlock::new);
	public static final IntegerProperty STORED_LOGS = IntegerProperty.create("stored_logs", 0, 1);
	/** Matches {@code chopping_block.json} element {@code [2,0,2]..[14,4,14]}. */
	private static final VoxelShape STUMP_SHAPE = Shapes.box(0.125, 0.0, 0.125, 0.875, 0.25, 0.875);

	public ChoppingBlock(BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(STORED_LOGS, 0));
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
		builder.add(STORED_LOGS);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return STUMP_SHAPE;
	}

	@Override
	protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return STUMP_SHAPE;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new ChoppingBlockEntity(pos, state);
	}

	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return null;
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		if (stack.isEmpty()) {
			return tryTakeStoredLogs(level, pos, state, player);
		}
		if (!isLogStack(stack)) {
			return InteractionResult.PASS;
		}
		if (level.isClientSide()) {
			// Always consume client interaction to prevent vanilla "place block next to stump" prediction flicker.
			return InteractionResult.SUCCESS;
		}
		BlockEntity be = level.getBlockEntity(pos);
		if (!(be instanceof ChoppingBlockEntity chopping)) {
			return InteractionResult.CONSUME;
		}
		if (!chopping.canStore(stack)) {
			return InteractionResult.CONSUME;
		}
		int inserted = player.getAbilities().instabuild
				? insertWithoutConsuming(chopping, stack)
				: chopping.insertFrom(stack);
		if (inserted > 0) {
			player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
			FirewoodStorageActions.playSound(level, pos, SoundEvents.WOOD_PLACE, 0.6f, 1.0f);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		return tryTakeStoredLogs(level, pos, state, player);
	}

	private static InteractionResult tryTakeStoredLogs(Level level, BlockPos pos, BlockState state, Player player) {
		BlockEntity be = level.getBlockEntity(pos);
		if (!(be instanceof ChoppingBlockEntity chopping)) {
			return InteractionResult.PASS;
		}
		if (!chopping.hasLogs()) {
			return InteractionResult.CONSUME;
		}
		if (!level.isClientSide()) {
			ItemStack removed = chopping.removeAll();
			if (!removed.isEmpty()) {
				FirewoodStorageActions.giveOrDrop(player, removed);
				FirewoodStorageActions.playSound(level, pos, SoundEvents.WOOD_HIT, 0.6f, 0.95f);
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide()) {
			BlockEntity be = level.getBlockEntity(pos);
			if (be instanceof ChoppingBlockEntity chopping && chopping.hasLogs()) {
				ItemStack removed = chopping.removeAll();
				if (!removed.isEmpty()) {
					popResource(level, pos, removed);
				}
			}
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	private static boolean isLogStack(ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		if (!(stack.getItem() instanceof BlockItem blockItem)) {
			return false;
		}
		BlockState blockState = blockItem.getBlock().defaultBlockState();
		return blockState.is(BlockTags.LOGS) || blockState.is(BlockTags.LOGS_THAT_BURN);
	}

	private static int insertWithoutConsuming(ChoppingBlockEntity chopping, ItemStack source) {
		ItemStack ghost = source.copyWithCount(source.getCount());
		return chopping.insertFrom(ghost);
	}
}
