package com.example.pathfinder;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;

/** Block queries used by the pathfinder. Unloaded chunks count as blocked. */
final class Cells {
	private static final MinecraftClient mc = MinecraftClient.getInstance();

	private Cells() {}

	static BlockState state(BlockPos p) {
		return mc.world.getBlockState(p);
	}

	static boolean loaded(BlockPos p) {
		return mc.world.getChunkManager().isChunkLoaded(p.getX() >> 4, p.getZ() >> 4);
	}

	static boolean harmful(BlockState s) {
		Block b = s.getBlock();
		return b == Blocks.FIRE || b == Blocks.SOUL_FIRE || b == Blocks.COBWEB || b == Blocks.SWEET_BERRY_BUSH
				|| b == Blocks.POWDER_SNOW || b == Blocks.WITHER_ROSE || b == Blocks.NETHER_PORTAL
				|| b == Blocks.END_PORTAL || b == Blocks.END_GATEWAY;
	}

	/** Body can occupy this cell. */
	static boolean passable(BlockPos p) {
		if (!loaded(p)) {
			return false;
		}
		BlockState s = state(p);
		if (!s.getFluidState().isEmpty()) {
			return false;
		}
		if (!s.getCollisionShape(mc.world, p).isEmpty()) {
			return false;
		}
		return !harmful(s);
	}

	/** A full-height solid block that can be stood on. */
	static boolean solidGround(BlockPos p) {
		if (!loaded(p)) {
			return false;
		}
		BlockState s = state(p);
		if (!s.getFluidState().isEmpty()) {
			return false;
		}
		VoxelShape shape = s.getCollisionShape(mc.world, p);
		if (shape.isEmpty()) {
			return false;
		}
		double top = shape.getMax(Direction.Axis.Y);
		if (top < 0.99 || top > 1.01) {
			return false;
		}
		Block b = s.getBlock();
		return b != Blocks.MAGMA_BLOCK && b != Blocks.CACTUS;
	}

	/** Safe to break: not unbreakable, no fluid above it, no lava next to it. */
	static boolean breakable(BlockPos p) {
		if (!loaded(p)) {
			return false;
		}
		BlockState s = state(p);
		if (s.isAir() || !s.getFluidState().isEmpty()) {
			return false;
		}
		if (s.getHardness(mc.world, p) < 0) {
			return false;
		}
		if (!mc.world.getFluidState(p.up()).isEmpty()) {
			return false;
		}
		if (mc.world.getFluidState(p.down()).isIn(FluidTags.LAVA)) {
			return false;
		}
		for (Direction d : Direction.Type.HORIZONTAL) {
			if (mc.world.getFluidState(p.offset(d)).isIn(FluidTags.LAVA)) {
				return false;
			}
		}
		return true;
	}

	static double breakCost(BlockPos p) {
		return 3.0 + Math.min(state(p).getHardness(mc.world, p), 30.0);
	}
}
