package com.firewood.block;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ChimneyCapBlock extends Block {
	private static final VoxelShape SHAPE = Shapes.or(
			Block.box(1.0, 0.0, 1.0, 15.0, 10.0, 15.0),
			Block.box(0.0, 9.0, 0.0, 16.0, 11.0, 16.0)
	);

	public ChimneyCapBlock(ResourceKey<Block> key) {
		super(BlockBehaviour.Properties.of()
				.mapColor(MapColor.STONE)
				.strength(2.0f, 6.0f)
				.sound(SoundType.DEEPSLATE_BRICKS)
				.noOcclusion()
				.requiresCorrectToolForDrops()
				.setId(key));
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}
}
