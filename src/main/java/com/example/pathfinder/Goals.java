package com.example.pathfinder;

import net.minecraft.util.math.BlockPos;

final class Goals {
	private Goals() {}

	static double octile(double dx, double dz) {
		dx = Math.abs(dx);
		dz = Math.abs(dz);
		return Math.max(dx, dz) + 0.41421356 * Math.min(dx, dz);
	}

	record Exact(BlockPos pos) implements Goal {
		@Override
		public boolean isAt(BlockPos p) {
			return p.equals(pos);
		}

		@Override
		public double heuristic(BlockPos p) {
			return octile(p.getX() - pos.getX(), p.getZ() - pos.getZ()) + Math.abs(p.getY() - pos.getY()) * 0.5;
		}
	}

	record XZ(int x, int z) implements Goal {
		@Override
		public boolean isAt(BlockPos p) {
			return p.getX() == x && p.getZ() == z;
		}

		@Override
		public double heuristic(BlockPos p) {
			return octile(p.getX() - x, p.getZ() - z);
		}
	}

	record Y(int y) implements Goal {
		@Override
		public boolean isAt(BlockPos p) {
			return p.getY() == y;
		}

		@Override
		public double heuristic(BlockPos p) {
			return Math.abs(p.getY() - y);
		}
	}

	/** Reach a spot within `range` of a block. `eye` measures from eye height, otherwise from the feet. */
	record Near(BlockPos pos, double range, boolean eye) implements Goal {
		Near(BlockPos pos, double range) {
			this(pos, range, true);
		}

		double dist(BlockPos p) {
			double ey = p.getY() + (eye ? 1.62 : 0.5);
			double dx = p.getX() - pos.getX();
			double dy = ey - (pos.getY() + 0.5);
			double dz = p.getZ() - pos.getZ();
			return Math.sqrt(dx * dx + dy * dy + dz * dz);
		}

		@Override
		public boolean isAt(BlockPos p) {
			return dist(p) <= range;
		}

		@Override
		public double heuristic(BlockPos p) {
			return Math.max(0.0, dist(p) - range);
		}
	}
}
