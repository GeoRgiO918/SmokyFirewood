package com.firewood.block;

import com.firewood.firewood.FirewoodType;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jetbrains.annotations.Nullable;

/**
 * Never placed in the world: exists so the client can resolve {@link net.minecraft.world.level.block.state.BlockState}
 * variants with different bark/end UV crops for one-voxel firewood in BER (pile + rack).
 */
public final class FirewoodBerPieceBlock extends Block {
	public static final IntegerProperty SLICE = IntegerProperty.create("slice", 0, 7);
	public static final EnumProperty<FirewoodType> WOOD = EnumProperty.create("wood", FirewoodType.class);
	public static final BooleanProperty STRIPPED = BooleanProperty.create("stripped");

	public FirewoodBerPieceBlock(BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
				.setValue(SLICE, 0)
				.setValue(WOOD, FirewoodType.OAK)
				.setValue(STRIPPED, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(SLICE, WOOD, STRIPPED);
	}

	@Override
	protected VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
		return Shapes.empty();
	}

	@Override
	protected VoxelShape getCollisionShape(BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
		return Shapes.empty();
	}

	@Override
	protected @Nullable VoxelShape getOcclusionShape(BlockState state) {
		return Shapes.empty();
	}

	@Override
	protected boolean propagatesSkylightDown(BlockState state) {
		return true;
	}
}
