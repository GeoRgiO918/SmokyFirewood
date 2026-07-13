package com.firewood.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.resources.ResourceKey;

public class ChimneyBlock extends Block {
	public ChimneyBlock(ResourceKey<Block> key) {
		super(BlockBehaviour.Properties.of()
				.mapColor(MapColor.STONE)
				.strength(2.0f, 6.0f)
				.sound(SoundType.DEEPSLATE_BRICKS)
				.requiresCorrectToolForDrops()
				.setId(key));
	}
}
