package com.firewood.smoke;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class SmokeFlowEngine {
	private SmokeFlowEngine() {
	}

	public record SmokeFlowResult(
			boolean ventedToSky,
			GridPos skySamplePos,
			List<GridPos> outletCaps,
			GridPos blockedPos,
			GridPos firstPipeEntry
	) {
		public boolean blocked() {
			return blockedPos != null;
		}
	}

	private record RiseResult(boolean ventedToSky, boolean blocked, GridPos pipeEntry, GridPos skySamplePos, GridPos blockedPos) {
	}

	private record PipeNetworkResult(List<GridPos> capsInNetwork, int maxDistanceToCap, GridPos highestNode) {
	}

	private record CapVentResult(List<GridPos> ventingCaps, GridPos blockedPos) {
	}

	public static SmokeFlowResult traceBurnerSmokeFlow(SmokeBlockView view, GridPos burnerPos, GridPos exhaustPos, int traceLengthLimit) {
		List<GridPos> entries = findSmokeEntries(view, burnerPos, exhaustPos);
		if (!entries.isEmpty()) {
			return mergeEntryResults(entries.stream().map(entry -> tracePipeNetwork(view, entry, traceLengthLimit)).toList());
		}
		return traceOpenExhaust(view, exhaustPos, traceLengthLimit);
	}

	public static SmokeFlowResult traceSmokeFlow(SmokeBlockView view, GridPos exhaustPos, int traceLengthLimit) {
		if (SmokeTopology.isPipeConnection(view, exhaustPos)) {
			return tracePipeNetwork(view, exhaustPos, traceLengthLimit);
		}
		return traceOpenExhaust(view, exhaustPos, traceLengthLimit);
	}

	public static boolean hasSmokeConnection(SmokeBlockView view, GridPos burnerPos, GridPos exhaustPos) {
		return !findSmokeEntries(view, burnerPos, exhaustPos).isEmpty();
	}

	public static List<GridPos> findSmokeEntries(SmokeBlockView view, GridPos burnerPos, GridPos exhaustPos) {
		Set<GridPos> entries = new LinkedHashSet<>();
		SmokeTopology.collectAdjacentPipeNodes(view, burnerPos, entries);
		if (!exhaustPos.equals(burnerPos)) {
			SmokeTopology.collectAdjacentPipeNodes(view, exhaustPos, entries);
		}
		return List.copyOf(entries);
	}

	private static SmokeFlowResult traceOpenExhaust(SmokeBlockView view, GridPos exhaustPos, int traceLengthLimit) {
		RiseResult rise = riseUntilPipeOrSky(view, exhaustPos);
		if (rise.ventedToSky()) {
			return new SmokeFlowResult(true, rise.skySamplePos(), List.of(), null, null);
		}
		if (rise.pipeEntry() != null) {
			SmokeFlowResult pipe = tracePipeNetwork(view, rise.pipeEntry(), traceLengthLimit);
			return new SmokeFlowResult(
					pipe.ventedToSky(),
					pipe.skySamplePos(),
					pipe.outletCaps(),
					pipe.blockedPos(),
					rise.pipeEntry()
			);
		}
		GridPos blocked = rise.blockedPos() != null ? rise.blockedPos() : exhaustPos;
		return new SmokeFlowResult(false, null, List.of(), blocked, null);
	}

	private static SmokeFlowResult tracePipeNetwork(SmokeBlockView view, GridPos entry, int traceLengthLimit) {
		PipeNetworkResult network = scanPipeNetwork(view, entry);
		if (network.capsInNetwork().isEmpty()) {
			GridPos blocked = network.highestNode() != null ? network.highestNode() : entry;
			return new SmokeFlowResult(false, null, List.of(), blocked, entry);
		}

		int limit = Math.max(1, traceLengthLimit);
		if (network.maxDistanceToCap() > limit) {
			return new SmokeFlowResult(false, null, List.of(), network.capsInNetwork().get(0), entry);
		}

		CapVentResult capVent = resolveCapVents(view, network.capsInNetwork());
		return new SmokeFlowResult(false, null, capVent.ventingCaps(), capVent.blockedPos(), entry);
	}

	private static CapVentResult resolveCapVents(SmokeBlockView view, List<GridPos> capsInNetwork) {
		GridPos blocked = null;
		for (GridPos capPos : capsInNetwork) {
			if (!canVentFromCap(view, capPos)) {
				GridPos trap = capObstructionPos(view, capPos);
				blocked = preferHigherBlockedPos(blocked, trap);
			}
		}
		return new CapVentResult(List.copyOf(capsInNetwork), blocked);
	}

	private static boolean canVentFromCap(SmokeBlockView view, GridPos capPos) {
		return riseUntilSky(view, capPos.above()).ventedToSky();
	}

	private static GridPos capObstructionPos(SmokeBlockView view, GridPos capPos) {
		GridPos above = capPos.above();
		if (SmokeTopology.isPipeConnection(view, above) || !SmokeTopology.allowsRise(view, above)) {
			return above;
		}
		RiseResult rise = riseUntilSky(view, above);
		if (rise.ventedToSky()) {
			return capPos;
		}
		if (rise.blockedPos() != null) {
			return rise.blockedPos();
		}
		return above;
	}

	private static SmokeFlowResult mergeEntryResults(List<SmokeFlowResult> entryResults) {
		Set<GridPos> caps = new LinkedHashSet<>();
		GridPos firstPipeEntry = null;
		GridPos blocked = null;

		for (SmokeFlowResult result : entryResults) {
			caps.addAll(result.outletCaps());
			firstPipeEntry = earlierPipeEntry(firstPipeEntry, result.firstPipeEntry());
			if (result.blocked()) {
				blocked = preferHigherBlockedPos(blocked, result.blockedPos());
			}
		}

		if (!caps.isEmpty()) {
			return new SmokeFlowResult(false, null, List.copyOf(caps), blocked, firstPipeEntry);
		}
		if (blocked != null) {
			return new SmokeFlowResult(false, null, List.of(), blocked, firstPipeEntry);
		}
		return new SmokeFlowResult(false, null, List.of(), null, firstPipeEntry);
	}

	private static RiseResult riseUntilPipeOrSky(SmokeBlockView view, GridPos startPos) {
		int maxY = view.getMaxBuildHeight() - 1;
		for (int y = startPos.y(); y <= maxY; y++) {
			GridPos cursor = new GridPos(startPos.x(), y, startPos.z());
			if (SmokeTopology.isPipeConnection(view, cursor)) {
				return new RiseResult(false, false, cursor, null, null);
			}
			if (SmokeTopology.allowsRise(view, cursor)) {
				if (view.canSeeSky(cursor)) {
					return new RiseResult(true, false, null, cursor, null);
				}
				continue;
			}
			return blockedRise(cursor, view);
		}
		return new RiseResult(false, true, null, null, startPos);
	}

	private static RiseResult riseUntilSky(SmokeBlockView view, GridPos startPos) {
		int maxY = view.getMaxBuildHeight() - 1;
		for (int y = startPos.y(); y <= maxY; y++) {
			GridPos cursor = new GridPos(startPos.x(), y, startPos.z());
			if (SmokeTopology.isPipeConnection(view, cursor)) {
				return blockedRise(cursor, view);
			}
			if (SmokeTopology.allowsRise(view, cursor)) {
				if (view.canSeeSky(cursor)) {
					return new RiseResult(true, false, null, cursor, null);
				}
				continue;
			}
			return blockedRise(cursor, view);
		}
		return new RiseResult(false, true, null, null, startPos);
	}

	private static RiseResult blockedRise(GridPos obstacle, SmokeBlockView view) {
		GridPos accumulation = obstacle.below();
		if (accumulation.y() < view.getMinBuildHeight()) {
			accumulation = obstacle;
		}
		return new RiseResult(false, true, null, null, accumulation);
	}

	private static PipeNetworkResult scanPipeNetwork(SmokeBlockView view, GridPos segmentEntry) {
		ArrayDeque<GridPos> queue = new ArrayDeque<>();
		Set<GridPos> visited = new HashSet<>();
		Map<GridPos, Integer> distance = new HashMap<>();
		queue.add(segmentEntry);
		visited.add(segmentEntry);
		distance.put(segmentEntry, 0);

		while (!queue.isEmpty()) {
			GridPos node = queue.removeFirst();
			int currentDistance = distance.getOrDefault(node, 0);
			for (GridPos delta : GridPos.HORIZONTAL_AND_UP) {
				GridPos next = node.offset(delta.x(), delta.y(), delta.z());
				if (visited.contains(next)) {
					continue;
				}
				if (SmokeTopology.isPipeNode(view, next)) {
					visited.add(next);
					queue.addLast(next);
					distance.put(next, currentDistance + 1);
				}
			}
		}

		List<GridPos> caps = new ArrayList<>();
		GridPos highestNode = segmentEntry;
		GridPos furthestNode = segmentEntry;
		int furthestDistance = 0;
		for (GridPos node : visited) {
			int nodeDistance = distance.getOrDefault(node, 0);
			if (nodeDistance > furthestDistance) {
				furthestDistance = nodeDistance;
				furthestNode = node;
			}
			if (node.y() > highestNode.y()) {
				highestNode = node;
			}
			if (SmokeTopology.isCap(view, node)) {
				caps.add(node);
			}
		}

		if (caps.isEmpty()) {
			return new PipeNetworkResult(List.of(), 0, furthestNode);
		}

		caps.sort((a, b) -> {
			int byY = Integer.compare(b.y(), a.y());
			if (byY != 0) {
				return byY;
			}
			int byX = Integer.compare(a.x(), b.x());
			if (byX != 0) {
				return byX;
			}
			return Integer.compare(a.z(), b.z());
		});

		int maxDistanceToCap = 0;
		for (GridPos capPos : caps) {
			maxDistanceToCap = Math.max(maxDistanceToCap, distance.getOrDefault(capPos, 0));
		}
		return new PipeNetworkResult(List.copyOf(caps), maxDistanceToCap, highestNode);
	}

	private static GridPos preferHigherBlockedPos(GridPos left, GridPos right) {
		if (left == null) {
			return right;
		}
		if (right == null) {
			return left;
		}
		return left.y() >= right.y() ? left : right;
	}

	private static GridPos earlierPipeEntry(GridPos left, GridPos right) {
		if (left == null) {
			return right;
		}
		if (right == null) {
			return left;
		}
		return left.y() <= right.y() ? left : right;
	}
}
