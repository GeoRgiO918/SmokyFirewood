package com.firewood.smoke;

import java.util.Set;

final class SmokeTopology {
	private SmokeTopology() {
	}

	static boolean isPipeConnection(SmokeBlockView view, GridPos pos) {
		SmokeBlockKind kind = view.getKind(pos);
		return kind == SmokeBlockKind.PIPE || kind == SmokeBlockKind.CAP;
	}

	static boolean isPipeNode(SmokeBlockView view, GridPos pos) {
		SmokeBlockKind kind = view.getKind(pos);
		return kind == SmokeBlockKind.PIPE || kind == SmokeBlockKind.CAP;
	}

	static boolean isCap(SmokeBlockView view, GridPos pos) {
		return view.getKind(pos) == SmokeBlockKind.CAP;
	}

	static boolean allowsRise(SmokeBlockView view, GridPos pos) {
		return switch (view.getKind(pos)) {
			case AIR, PIPE, CAP -> true;
			case SOLID -> false;
		};
	}

	static void collectAdjacentPipeNodes(SmokeBlockView view, GridPos center, Set<GridPos> entries) {
		addIfPipe(view, center.above(), entries);
		addIfPipe(view, center.below(), entries);
		addIfPipe(view, center.north(), entries);
		addIfPipe(view, center.south(), entries);
		addIfPipe(view, center.west(), entries);
		addIfPipe(view, center.east(), entries);
	}

	private static void addIfPipe(SmokeBlockView view, GridPos pos, Set<GridPos> entries) {
		if (isPipeConnection(view, pos)) {
			entries.add(pos);
		}
	}
}
