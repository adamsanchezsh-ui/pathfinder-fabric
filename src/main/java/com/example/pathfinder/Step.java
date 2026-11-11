package com.example.pathfinder;

import net.minecraft.util.math.BlockPos;

import java.util.List;

/** One move of a path: the position to stand on and the cells that must be broken first. */
record Step(BlockPos pos, List<BlockPos> breaks) {}
