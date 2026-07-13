package com.firewood.world;

import com.firewood.FirewoodConfig;
import com.firewood.registry.ModBlocks;
import com.firewood.smoke.GridPos;
import com.firewood.smoke.SmokeBlockKind;
import com.firewood.smoke.SmokeBlockView;
import com.firewood.smoke.SmokeFlowEngine;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

final class ModSmokeViews {
	private ModSmokeViews() {
	}

	static SmokeBlockView from(Level level) {
		return new SmokeBlockView() {
			@Override
			public SmokeBlockKind getKind(GridPos pos) {
				BlockState state = level.getBlockState(toBlockPos(pos));
				if (ModBlocks.isSmokeOutletCap(state)) {
					return SmokeBlockKind.CAP;
				}
				if (ModBlocks.isSmokeNode(state)) {
					return SmokeBlockKind.PIPE;
				}
				if (state.isAir()) {
					return SmokeBlockKind.AIR;
				}
				if (FirewoodConfig.ventThroughGlass && (state.is(Blocks.GLASS) || state.is(Blocks.GLASS_PANE))) {
					return SmokeBlockKind.AIR;
				}
				if (state.canBeReplaced()) {
					return SmokeBlockKind.AIR;
				}
				if (state.isSolidRender()) {
					return SmokeBlockKind.SOLID;
				}
				return SmokeBlockKind.AIR;
			}

			@Override
			public boolean canSeeSky(GridPos pos) {
				return level.canSeeSky(toBlockPos(pos));
			}

			@Override
			public int getMinBuildHeight() {
				return level.getMinY();
			}

			@Override
			public int getMaxBuildHeight() {
				return level.getMinY() + level.getHeight();
			}
		};
	}

	static GridPos toGridPos(BlockPos pos) {
		return new GridPos(pos.getX(), pos.getY(), pos.getZ());
	}

	static BlockPos toBlockPos(GridPos pos) {
		return new BlockPos(pos.x(), pos.y(), pos.z());
	}

	static List<BlockPos> toBlockPosList(List<GridPos> positions) {
		return positions.stream().map(ModSmokeViews::toBlockPos).toList();
	}
}
