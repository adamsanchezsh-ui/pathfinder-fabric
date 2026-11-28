package com.example.pathfinder;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.util.ArrayList;
import java.util.List;

/** Digs a straight 1x2 tunnel in the facing direction, stopping before liquids or missing floor. */
final class TunnelTask implements Task {
	private final int length;
	private final PathExecutor exec = new PathExecutor();
	private boolean failed;

	TunnelTask(int length) {
		this.length = length;
	}

	@Override
	public void start() {
		MinecraftClient mc = MinecraftClient.getInstance();
		Direction dir = mc.player.getHorizontalFacing();
		BlockPos origin = mc.player.getBlockPos();
		List<Step> steps = new ArrayList<>();
		for (int i = 1; i <= length; i++) {
			BlockPos pos = origin.offset(dir, i);
			if (!Cells.solidGround(pos.down())) {
				Chat.say("Tunnel stops after " + (i - 1) + " blocks (no solid floor).");
				break;
			}
			List<BlockPos> breaks = new ArrayList<>();
			boolean blocked = false;
			for (BlockPos c : new BlockPos[]{pos, pos.up()}) {
				if (!Cells.passable(c)) {
					if (Cells.breakable(c)) {
						breaks.add(c);
					} else {
						blocked = true;
					}
				}
			}
			if (blocked) {
				Chat.say("Tunnel stops after " + (i - 1) + " blocks (unsafe or unbreakable block).");
				break;
			}
			steps.add(new Step(pos, breaks));
		}
		if (steps.isEmpty()) {
			Chat.error("Tunnel: can't dig here.");
			failed = true;
			return;
		}
		exec.set(new Path(steps, true));
	}

	@Override
	public Status tick() {
		if (failed) {
			return Status.FAILED;
		}
		Status s = exec.tick();
		if (s == Status.DONE) {
			Chat.say("Tunnel finished.");
		} else if (s == Status.FAILED) {
			Chat.say("Tunnel interrupted.");
		}
		return s;
	}

	@Override
	public void cancel() {
		exec.stop();
	}
}
