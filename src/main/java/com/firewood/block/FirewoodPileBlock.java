package com.firewood.block;

import com.firewood.block.entity.FirewoodPileBlockEntity;
import com.firewood.firewood.FirewoodStorageActions;
import com.firewood.firewood.FirewoodStackInBlockLimits;
import com.firewood.firewood.FirewoodType;
import com.firewood.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.minecraft.sounds.SoundEvents;
import com.mojang.serialization.MapCodec;

import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FirewoodPileBlock extends BaseEntityBlock {
	public static final MapCodec<FirewoodPileBlock> CODEC = BlockBehaviour.simpleCodec(FirewoodPileBlock::new);
	public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
	public static final IntegerProperty PIECES = IntegerProperty.create("pieces", 1, FirewoodStackInBlockLimits.MAX_LOGS);
	public static final EnumProperty<FirewoodType> WOOD = EnumProperty.create("wood", FirewoodType.class);
	public static final BooleanProperty STRIPPED = BooleanProperty.create("stripped");

	private static final VoxelShape[] SHAPES = createShapes();

	public FirewoodPileBlock(BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.defaultBlockState()
				.setValue(FACING, Direction.NORTH)
				.setValue(PIECES, 1)
				.setValue(WOOD, FirewoodType.OAK)
				.setValue(STRIPPED, false));
	}

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}

	private static VoxelShape[] createShapes() {
		VoxelShape[] shapes = new VoxelShape[FirewoodStackInBlockLimits.MAX_LOGS];
		for (int pieceCount = 1; pieceCount <= FirewoodStackInBlockLimits.MAX_LOGS; pieceCount++) {
			VoxelShape shape = Shapes.empty();
			for (int j = 0; j < pieceCount; j++) {
				int row = j / FirewoodStackInBlockLimits.STRIPS_ALONG_Z;
				int col = j % FirewoodStackInBlockLimits.STRIPS_ALONG_Z;
				double y1 = row / (double) FirewoodStackInBlockLimits.ROWS_ALONG_Y;
				double z1 = col / (double) FirewoodStackInBlockLimits.STRIPS_ALONG_Z;
				double y2 = (row + 1) / (double) FirewoodStackInBlockLimits.ROWS_ALONG_Y;
				double z2 = (col + 1) / (double) FirewoodStackInBlockLimits.STRIPS_ALONG_Z;
				shape = Shapes.or(shape, Shapes.box(0.0, y1, z1, 1.0, y2, z2));
			}
			shapes[pieceCount - 1] = shape;
		}
		return shapes;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, PIECES, WOOD, STRIPPED);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		FirewoodType stackType = ModItems.getFirewoodType(ctx.getItemInHand());
		boolean stackStripped = ModItems.isStrippedFirewood(ctx.getItemInHand());
		BlockState state = ctx.getLevel().getBlockState(ctx.getClickedPos());
		if (state.is(this)) {
			// Shift+RMB is reserved for taking logs from pile, never for adding by replacement flow.
			if (ctx.isSecondaryUseActive()) {
				return null;
			}
			if (!canAcceptFirewood(state, ctx.getItemInHand())) {
				return null;
			}
			int pieces = state.getValue(PIECES);
			return state.setValue(PIECES, pieces + 1);
		}
		BlockState placed = super.getStateForPlacement(ctx);
		return placed == null
				? null
				: placed.setValue(FACING, FirewoodRackBlock.placementFacing(ctx))
						.setValue(WOOD, stackType)
						.setValue(STRIPPED, stackStripped);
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
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.INVISIBLE;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new FirewoodPileBlockEntity(pos, state);
	}

	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return null;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return BlockShapeRotation.rotateHorizontal(SHAPES[state.getValue(PIECES) - 1], state.getValue(FACING));
	}

	@Override
	public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		BlockPos below = pos.below();
		return Block.canSupportRigidBlock(level, below);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
		return direction == Direction.DOWN && !this.canSurvive(state, level, pos)
				? Blocks.AIR.defaultBlockState()
				: super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		if (player.isShiftKeyDown()) {
			return shiftTakeOneFirewood(level, pos, state, player);
		}
		if (ModItems.isFirewood(stack)) {
			if (canAcceptFirewood(state, stack)) {
				if (!level.isClientSide()) {
					level.setBlock(pos, state.setValue(PIECES, state.getValue(PIECES) + 1), Block.UPDATE_ALL);
					FirewoodStorageActions.playSound(level, pos, SoundEvents.WOOD_STEP, 0.6f, 1.1f);
					player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
					if (!player.getAbilities().instabuild) {
						stack.shrink(1);
					}
				}
				return FirewoodStorageActions.handledResult(level);
			}
			// Firewood in hand + click on pile should never fall back to vanilla placement nearby.
			return InteractionResult.CONSUME;
		}
		return InteractionResult.PASS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		return player.isShiftKeyDown()
				? shiftTakeOneFirewood(level, pos, state, player)
				: InteractionResult.PASS;
	}

	@Override
	public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
		if (context.isSecondaryUseActive()) {
			return false;
		}
		return canAcceptFirewood(state, context.getItemInHand());
	}

	@Override
	protected boolean isPathfindable(BlockState state, PathComputationType pathType) {
		return false;
	}

	@Override
	protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
		return 1.0f;
	}

	@Override
	protected List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
		ItemStack stack = new ItemStack(
				ModItems.getFirewoodItem(state.getValue(WOOD), state.getValue(STRIPPED)),
				state.getValue(PIECES)
		);
		return List.of(stack);
	}

	@Override
	protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
		return new ItemStack(
				ModItems.getFirewoodItem(state.getValue(WOOD), state.getValue(STRIPPED)),
				state.getValue(PIECES)
		);
	}

	public static int getPieces(BlockState state) {
		return state.getValue(PIECES);
	}

	public static InteractionResult shiftTakeOneFirewood(Level level, BlockPos pos, BlockState state, Player player) {
		ItemStack taken = new ItemStack(
				ModItems.getFirewoodItem(state.getValue(WOOD), state.getValue(STRIPPED)),
				1
		);
		if (!FirewoodStorageActions.canInsertIntoSelectedSlot(player, taken)) {
			return InteractionResult.CONSUME;
		}
		if (!level.isClientSide()) {
			int pieces = state.getValue(PIECES);
			BlockState next = pieces > 1
					? state.setValue(PIECES, pieces - 1)
					: Blocks.AIR.defaultBlockState();
			level.setBlock(pos, next, Block.UPDATE_ALL);
			FirewoodStorageActions.insertIntoSelectedSlot(player, taken);
			FirewoodStorageActions.playSound(level, pos, SoundEvents.WOOD_HIT, 0.5f, 1.05f);
		}
		return FirewoodStorageActions.handledResult(level);
	}

	private static boolean canAcceptFirewood(BlockState state, ItemStack stack) {
		return ModItems.isFirewood(stack)
				&& state.getValue(PIECES) < FirewoodStackInBlockLimits.MAX_LOGS
				&& state.getValue(WOOD) == ModItems.getFirewoodType(stack)
				&& state.getValue(STRIPPED) == ModItems.isStrippedFirewood(stack);
	}
}
