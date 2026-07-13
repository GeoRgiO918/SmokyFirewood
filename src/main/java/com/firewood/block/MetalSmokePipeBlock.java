package com.firewood.block;

import com.firewood.registry.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MetalSmokePipeBlock extends Block {
	public static final BooleanProperty NORTH = BooleanProperty.create("north");
	public static final BooleanProperty SOUTH = BooleanProperty.create("south");
	public static final BooleanProperty EAST = BooleanProperty.create("east");
	public static final BooleanProperty WEST = BooleanProperty.create("west");
	public static final BooleanProperty UP = BooleanProperty.create("up");
	public static final BooleanProperty DOWN = BooleanProperty.create("down");

	private static final VoxelShape CENTER = Block.box(4.0, 4.0, 4.0, 12.0, 12.0, 12.0);
	private static final VoxelShape NORTH_ARM = Block.box(4.0, 4.0, 0.0, 12.0, 12.0, 4.0);
	private static final VoxelShape SOUTH_ARM = Block.box(4.0, 4.0, 12.0, 12.0, 12.0, 16.0);
	private static final VoxelShape EAST_ARM = Block.box(12.0, 4.0, 4.0, 16.0, 12.0, 12.0);
	private static final VoxelShape WEST_ARM = Block.box(0.0, 4.0, 4.0, 4.0, 12.0, 12.0);
	private static final VoxelShape UP_ARM = Block.box(4.0, 12.0, 4.0, 12.0, 16.0, 12.0);
	private static final VoxelShape DOWN_ARM = Block.box(4.0, 0.0, 4.0, 12.0, 4.0, 12.0);

	public MetalSmokePipeBlock(ResourceKey<Block> key) {
		super(BlockBehaviour.Properties.of()
				.mapColor(MapColor.METAL)
				.strength(3.0f, 6.0f)
				.sound(SoundType.METAL)
				.requiresCorrectToolForDrops()
				.noOcclusion()
				.setId(key));
		this.registerDefaultState(this.stateDefinition.any()
				.setValue(NORTH, false)
				.setValue(SOUTH, false)
				.setValue(EAST, false)
				.setValue(WEST, false)
				.setValue(UP, false)
				.setValue(DOWN, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(NORTH, SOUTH, EAST, WEST, UP, DOWN);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockPos pos = context.getClickedPos();
		BlockGetter level = context.getLevel();
		return this.defaultBlockState()
				.setValue(NORTH, canConnectTo(level, pos.relative(Direction.NORTH)))
				.setValue(SOUTH, canConnectTo(level, pos.relative(Direction.SOUTH)))
				.setValue(EAST, canConnectTo(level, pos.relative(Direction.EAST)))
				.setValue(WEST, canConnectTo(level, pos.relative(Direction.WEST)))
				.setValue(UP, canConnectTo(level, pos.relative(Direction.UP)))
				.setValue(DOWN, canConnectTo(level, pos.relative(Direction.DOWN)));
	}

	@Override
	protected BlockState updateShape(
			BlockState state,
			LevelReader level,
			ScheduledTickAccess scheduledTickAccess,
			BlockPos pos,
			Direction direction,
			BlockPos neighborPos,
			BlockState neighborState,
			RandomSource random
	) {
		return state.setValue(propertyFor(direction), canConnectTo(level, neighborPos));
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		VoxelShape shape = CENTER;
		if (state.getValue(NORTH)) {
			shape = Shapes.or(shape, NORTH_ARM);
		}
		if (state.getValue(SOUTH)) {
			shape = Shapes.or(shape, SOUTH_ARM);
		}
		if (state.getValue(EAST)) {
			shape = Shapes.or(shape, EAST_ARM);
		}
		if (state.getValue(WEST)) {
			shape = Shapes.or(shape, WEST_ARM);
		}
		if (state.getValue(UP)) {
			shape = Shapes.or(shape, UP_ARM);
		}
		if (state.getValue(DOWN)) {
			shape = Shapes.or(shape, DOWN_ARM);
		}
		return shape;
	}

	private static BooleanProperty propertyFor(Direction direction) {
		return switch (direction) {
			case NORTH -> NORTH;
			case SOUTH -> SOUTH;
			case EAST -> EAST;
			case WEST -> WEST;
			case UP -> UP;
			case DOWN -> DOWN;
		};
	}

	private static boolean canConnectTo(BlockGetter level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		return ModBlocks.isSmokeNode(state) || ModBlocks.isVanillaSmokeSource(state);
	}
}
