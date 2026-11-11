package com.example.pathfinder;

import net.minecraft.util.math.BlockPos;

interface Goal {
	boolean isAt(BlockPos p);

	double heuristic(BlockPos p);
}
