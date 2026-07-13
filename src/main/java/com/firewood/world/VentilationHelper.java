package com.firewood.world;

import com.firewood.FirewoodConfig;
import com.firewood.smoke.SmokeFlowEngine;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.List;

public final class VentilationHelper {
	private VentilationHelper() {
	}

	public record SmokeFlowResult(
			boolean ventedToSky,
			BlockPos skySamplePos,
			List<BlockPos> outletCaps,
			BlockPos blockedPos,
			BlockPos firstPipeEntry
	) {
		public boolean blocked() {
			return blockedPos != null;
		}

		public boolean ducted() {
			return firstPipeEntry != null;
		}
	}

	public static boolean canVentToSky(Level level, BlockPos exhaustPos) {
		return traceSmokeFlow(level, exhaustPos).ventedToSky();
	}

	public static SmokeFlowResult traceBurnerSmokeFlow(Level level, BlockPos burnerPos, BlockPos exhaustPos) {
		return fromEngine(SmokeFlowEngine.traceBurnerSmokeFlow(
				ModSmokeViews.from(level),
				ModSmokeViews.toGridPos(burnerPos),
				ModSmokeViews.toGridPos(exhaustPos),
				FirewoodConfig.chimneyTraceLengthLimit
		));
	}

	public static SmokeFlowResult traceSmokeFlow(Level level, BlockPos exhaustPos) {
		return fromEngine(SmokeFlowEngine.traceSmokeFlow(
				ModSmokeViews.from(level),
				ModSmokeViews.toGridPos(exhaustPos),
				FirewoodConfig.chimneyTraceLengthLimit
		));
	}

	public static boolean hasSmokeConnection(Level level, BlockPos burnerPos, BlockPos exhaustPos) {
		return SmokeFlowEngine.hasSmokeConnection(
				ModSmokeViews.from(level),
				ModSmokeViews.toGridPos(burnerPos),
				ModSmokeViews.toGridPos(exhaustPos)
		);
	}

	/** @deprecated use {@link #hasSmokeConnection(Level, BlockPos, BlockPos)} */
	@Deprecated
	public static boolean hasAdjacentSmokeDuct(Level level, BlockPos burnerPos) {
		return hasSmokeConnection(level, burnerPos, burnerPos.above());
	}

	public static List<BlockPos> findSmokeEntries(Level level, BlockPos burnerPos, BlockPos exhaustPos) {
		return ModSmokeViews.toBlockPosList(SmokeFlowEngine.findSmokeEntries(
				ModSmokeViews.from(level),
				ModSmokeViews.toGridPos(burnerPos),
				ModSmokeViews.toGridPos(exhaustPos)
		));
	}

	private static SmokeFlowResult fromEngine(SmokeFlowEngine.SmokeFlowResult result) {
		return new SmokeFlowResult(
				result.ventedToSky(),
				result.skySamplePos() != null ? ModSmokeViews.toBlockPos(result.skySamplePos()) : null,
				ModSmokeViews.toBlockPosList(result.outletCaps()),
				result.blockedPos() != null ? ModSmokeViews.toBlockPos(result.blockedPos()) : null,
				result.firstPipeEntry() != null ? ModSmokeViews.toBlockPos(result.firstPipeEntry()) : null
		);
	}
}
