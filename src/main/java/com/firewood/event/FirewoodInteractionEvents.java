package com.firewood.event;

import com.firewood.client.SplittingUiBridge;
import com.firewood.block.FirewoodPileBlock;
import com.firewood.block.FirewoodRackBlock;
import com.firewood.block.entity.ChoppingBlockEntity;
import com.firewood.registry.ModBlocks;
import com.firewood.registry.ModItems;

import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class FirewoodInteractionEvents {
	private FirewoodInteractionEvents() {
	}

	public static void register() {
		UseBlockCallback.EVENT.register((Player player, Level level, InteractionHand hand, BlockHitResult hitResult) -> {
			if (hand != InteractionHand.MAIN_HAND) {
				return InteractionResult.PASS;
			}
			if (!player.isShiftKeyDown()) {
				return InteractionResult.PASS;
			}
			BlockPos pos = hitResult.getBlockPos();
			BlockState state = level.getBlockState(pos);
			if (state.is(ModBlocks.FIREWOOD_PILE)) {
				return FirewoodPileBlock.shiftTakeOneFirewood(level, pos, state, player);
			}
			if (state.is(ModBlocks.FIREWOOD_RACK)) {
				return FirewoodRackBlock.shiftTakeFirewood(level, pos, state, player);
			}
			return InteractionResult.PASS;
		});

		AttackBlockCallback.EVENT.register((Player player, Level level, InteractionHand hand, BlockPos pos, Direction direction) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (!stack.is(ModItems.SPLITTING_AXE)) {
				return InteractionResult.PASS;
			}
			BlockState state = level.getBlockState(pos);
			if (!state.is(ModBlocks.CHOPPING_BLOCK)) {
				return InteractionResult.PASS;
			}
			if (state.hasProperty(com.firewood.block.ChoppingBlock.STORED_LOGS)
					&& state.getValue(com.firewood.block.ChoppingBlock.STORED_LOGS) <= 0) {
				return InteractionResult.PASS;
			}
			BlockEntity be = level.getBlockEntity(pos);
			if (!(be instanceof ChoppingBlockEntity chopping) || !chopping.hasLogs()) {
				return InteractionResult.PASS;
			}
			if (level.isClientSide()) {
				SplittingUiBridge.OPEN_MINIGAME.accept(pos);
			}
			return InteractionResult.SUCCESS;
		});
	}
}
