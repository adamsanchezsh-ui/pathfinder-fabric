package com.example.pathfinder;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.List;

/** Walks a path step by step: breaks required blocks, turns smoothly, jumps when climbing. */
final class PathExecutor {
	private static final MinecraftClient mc = MinecraftClient.getInstance();

	private List<Step> steps = List.of();
	private int idx;
	private Vec3d lastPos;
	private int still;
	private int cooldown;

	void set(Path path) {
		steps = path.steps();
		idx = 0;
		lastPos = null;
		still = 0;
		cooldown = 0;
	}

	void stop() {
		steps = List.of();
		idx = 0;
		Input.release();
	}

	Status tick() {
		ClientPlayerEntity p = mc.player;
		if (idx >= steps.size()) {
			Input.release();
			return Status.DONE;
		}
		if (cooldown > 0) {
			cooldown--;
			Input.release();
			return Status.RUNNING;
		}

		BlockPos feet = p.getBlockPos();
		for (int i = Math.min(steps.size() - 1, idx + 2); i >= idx; i--) {
			BlockPos sp = steps.get(i).pos();
			if (sp.equals(feet) && p.isOnGround()
					&& Math.hypot(sp.getX() + 0.5 - p.getX(), sp.getZ() + 0.5 - p.getZ()) < 0.6) {
				idx = i + 1;
				still = 0;
				break;
			}
		}
		if (idx >= steps.size()) {
			Input.release();
			return Status.DONE;
		}

		Step st = steps.get(idx);
		if (feet.getSquaredDistance(st.pos()) > 36) {
			Input.release();
			return Status.FAILED;
		}

		for (BlockPos b : st.breaks()) {
			if (!Cells.passable(b)) {
				Input.release();
				Miner.Result r = Miner.mine(b);
				if (r == Miner.Result.FAIL) {
					return Status.FAILED;
				}
				if (r == Miner.Result.DONE) {
					cooldown = Settings.breakDelay;
				}
				return Status.RUNNING;
			}
		}

		Vec3d pos = p.getPos();
		Vec3d tgt = new Vec3d(st.pos().getX() + 0.5, st.pos().getY(), st.pos().getZ() + 0.5);
		double dx = tgt.x - pos.x;
		double dz = tgt.z - pos.z;
		double hdist = Math.hypot(dx, dz);
		float wantYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
		float rem = Math.abs(MathHelper.wrapDegrees(wantYaw - p.getYaw()));
		if (hdist > 0.25) {
			Look.rotate(wantYaw, 0.0f, 0.0);
		} else {
			Look.rotate(p.getYaw(), 0.0f, 0.0);
		}

		boolean forward = hdist > 0.2 && rem < 60.0f;
		boolean jump = p.isOnGround() && tgt.y - pos.y > 0.5 && hdist < 1.3;
		boolean sprint = Settings.sprint && forward && rem < 15.0f && hdist > 2.0 && !jump;
		Input.set(forward, jump, sprint);

		if (forward) {
			if (lastPos != null && pos.squaredDistanceTo(lastPos) < 0.0004 && p.isOnGround()) {
				still++;
			} else {
				still = 0;
			}
			lastPos = pos;
			if (still > 50) {
				Input.release();
				return Status.FAILED;
			}
		}
		return Status.RUNNING;
	}
}
