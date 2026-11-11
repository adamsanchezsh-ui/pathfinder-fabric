package com.example.pathfinder;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/** Breaks one block per call-tick. If another breakable block is in the way, that one is broken first. */
final class Miner {
	enum Result { WORKING, DONE, FAIL }

	static final double REACH = 4.4;
	private static final MinecraftClient mc = MinecraftClient.getInstance();

	private Miner() {}

	static Result mine(BlockPos target) {
		ClientPlayerEntity p = mc.player;
		if (mc.world.getBlockState(target).isAir()) {
			return Result.DONE;
		}
		Vec3d eye = p.getEyePos();
		Vec3d center = Vec3d.ofCenter(target);
		if (eye.distanceTo(center) > REACH) {
			return Result.FAIL;
		}
		BlockHitResult hit = mc.world.raycast(new RaycastContext(eye, center,
				RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, p));
		boolean hitBlock = hit.getType() == HitResult.Type.BLOCK;
		BlockPos tb = hitBlock ? hit.getBlockPos() : target;
		if (!Cells.breakable(tb)) {
			return Result.FAIL;
		}
		Vec3d aim = hitBlock ? hit.getPos() : center;
		if (!Look.toward(aim, 4.0)) {
			return Result.WORKING;
		}
		Direction side = hitBlock ? hit.getSide() : Direction.UP;
		BlockState st = mc.world.getBlockState(tb);
		Tools.selectBest(st);
		mc.interactionManager.updateBlockBreakingProgress(tb, side);
		p.swingHand(Hand.MAIN_HAND);
		return Result.WORKING;
	}
}
