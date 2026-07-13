package com.firewood.smoke;

public record GridPos(int x, int y, int z) {
	public static final GridPos[] HORIZONTAL_AND_UP = {
			new GridPos(0, 1, 0),
			new GridPos(0, 0, -1),
			new GridPos(0, 0, 1),
			new GridPos(-1, 0, 0),
			new GridPos(1, 0, 0)
	};

	public GridPos offset(int dx, int dy, int dz) {
		return new GridPos(x + dx, y + dy, z + dz);
	}

	public GridPos above() {
		return offset(0, 1, 0);
	}

	public GridPos below() {
		return offset(0, -1, 0);
	}

	public GridPos east() {
		return offset(1, 0, 0);
	}

	public GridPos north() {
		return offset(0, 0, -1);
	}

	public GridPos south() {
		return offset(0, 0, 1);
	}

	public GridPos west() {
		return offset(-1, 0, 0);
	}

	public GridPos north(int steps) {
		return offset(0, 0, -steps);
	}

	public GridPos east(int steps) {
		return offset(steps, 0, 0);
	}

	public GridPos above(int steps) {
		return offset(0, steps, 0);
	}
}
