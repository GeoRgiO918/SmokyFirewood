package com.firewood.item;

import com.firewood.balance.FirewoodBalance;
import com.firewood.world.HiveSmokerHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class CopperBeeSmokerItem extends Item {
	public CopperBeeSmokerItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		BlockState state = level.getBlockState(pos);
		if (!state.is(Blocks.BEEHIVE) && !state.is(Blocks.BEE_NEST)) {
			return InteractionResult.PASS;
		}

		Player player = context.getPlayer();
		level.playSound(player, pos, SoundEvents.SMOKER_SMOKE, SoundSource.PLAYERS, 1.0f, 1.0f);

		if (!level.isClientSide()) {
			HiveSmokerHelper.smokeHive(level, pos, level.getGameTime() + FirewoodBalance.BEE_SMOKER_DURATION_TICKS);
			HiveSmokerHelper.spawnBurstSmoke((ServerLevel) level, pos);
			if (player != null) {
				ItemStack stack = context.getItemInHand();
				InteractionHand hand = context.getHand();
				stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
			}
		}

		return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
	}
}
