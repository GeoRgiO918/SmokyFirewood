package com.firewood.network;

import com.firewood.balance.FirewoodBalance;
import com.firewood.block.ChoppingBlock;
import com.firewood.block.entity.ChoppingBlockEntity;
import com.firewood.registry.ModBlocks;
import com.firewood.registry.ModItems;
import com.firewood.registry.ModSounds;
import com.firewood.splitting.SplitScoringPolicy;
import com.firewood.splitting.SplitTier;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class FirewoodNetworking {
	private FirewoodNetworking() {
	}

	public static void registerPayloadTypes() {
		PayloadTypeRegistry.serverboundPlay().register(SplitLogResultPayload.TYPE, SplitLogResultPayload.CODEC);
	}

	public static void registerServer() {
		ServerPlayNetworking.registerGlobalReceiver(SplitLogResultPayload.TYPE, (payload, context) -> {
			context.server().execute(() -> handleSplitResult(context.player(), payload));
		});
	}

	private static void handleSplitResult(ServerPlayer player, SplitLogResultPayload payload) {
		ServerLevel level = player.level();
		BlockPos pos = payload.pos();
		SplitTier tier = SplitScoringPolicy.resolveTier(payload.markerPosition());

		double distSq = player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
		if (distSq > FirewoodBalance.SPLIT_ACTION_MAX_DISTANCE_SQ) {
			return;
		}

		ItemStack axe = player.getMainHandItem();
		if (!axe.is(ModItems.SPLITTING_AXE)) {
			return;
		}

		BlockState state = level.getBlockState(pos);
		if (!state.is(ModBlocks.CHOPPING_BLOCK)) {
			return;
		}
		if (state.hasProperty(ChoppingBlock.STORED_LOGS) && state.getValue(ChoppingBlock.STORED_LOGS) <= 0) {
			return;
		}
		if (!(level.getBlockEntity(pos) instanceof ChoppingBlockEntity chopping) || !chopping.hasLogs()) {
			return;
		}

		ItemStack consumedLog = chopping.consumeOneLog();
		if (consumedLog.isEmpty()) {
			return;
		}
		Item firewoodItem = resolveFirewoodFromStoredLog(consumedLog);

		level.playSound(null, pos, ModSounds.WOOD_SPLIT, SoundSource.BLOCKS, 1.0f, 1.0f);
		for (ItemStack drop : tier.dropStacks(firewoodItem)) {
			spawnDrop(level, pos, drop);
		}

		axe.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
	}

	private static Item resolveFirewoodFromStoredLog(ItemStack storedLog) {
		if (storedLog.getItem() instanceof BlockItem blockItem) {
			BlockState state = blockItem.getBlock().defaultBlockState();
			if (state.is(BlockTags.LOGS)) {
				return ModItems.getFirewoodForLog(state);
			}
		}
		return ModItems.FIREWOOD;
	}

	private static void spawnDrop(ServerLevel level, BlockPos pos, ItemStack stack) {
		if (stack.isEmpty()) {
			return;
		}
		double x = pos.getX() + 0.5 + (level.getRandom().nextDouble() - 0.5) * 0.4;
		double y = pos.getY() + 0.2 + level.getRandom().nextDouble() * 0.2;
		double z = pos.getZ() + 0.5 + (level.getRandom().nextDouble() - 0.5) * 0.4;
		ItemEntity entity = new ItemEntity(level, x, y, z, stack);
		entity.setDeltaMovement(new Vec3((level.getRandom().nextDouble() - 0.5) * 0.08, 0.12, (level.getRandom().nextDouble() - 0.5) * 0.08));
		level.addFreshEntity(entity);
	}
}
