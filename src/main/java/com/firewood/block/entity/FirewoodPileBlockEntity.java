package com.firewood.block.entity;

import com.firewood.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Empty BE so the pile uses a client BER for a subtle tilt; gameplay data is only in block state. */
public final class FirewoodPileBlockEntity extends BlockEntity {
	public FirewoodPileBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.FIREWOOD_PILE, pos, state);
	}
}
