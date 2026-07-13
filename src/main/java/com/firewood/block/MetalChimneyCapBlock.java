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

public class MetalChimneyCapBlock extends Block {
	private static final VoxelShape SHAPE = Shapes.or(
			Block.box(4.0, 0.0, 4.0, 12.0, 10.0, 12.0),
			Block.box(5.0, 10.0, 5.0, 6.0, 13.0, 6.0),
			Block.box(5.0, 10.0, 10.0, 6.0, 13.0, 11.0),
			Block.box(10.0, 10.0, 5.0, 11.0, 13.0, 6.0),
			Block.box(10.0, 10.0, 10.0, 11.0, 13.0, 11.0),
			Block.box(4.0, 11.0, 4.0, 12.0, 13.0, 12.0)
	);

	public MetalChimneyCapBlock(ResourceKey<Block> key) {
		super(BlockBehaviour.Properties.of()
				.mapColor(MapColor.METAL)
				.strength(3.0f, 6.0f)
				.sound(SoundType.METAL)
				.noOcclusion()
				.requiresCorrectToolForDrops()
				.setId(key));
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}
}
