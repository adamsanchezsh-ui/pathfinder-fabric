package com.example.pathfinder;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/** Wanders toward areas it has not been to yet. */
final class ExploreTask implements Task {
	private final Random rng = new Random();
	private final PathRunner runner = new PathRunner();
	private final Set<Long> visited = new HashSet<>();
	private boolean active;
	private int failures;

	private static long cell(int x, int z) {
		return ((long) Math.floorDiv(x, 64) << 32) ^ (Math.floorDiv(z, 64) & 0xFFFFFFFFL);
	}

	private void pick() {
		BlockPos o = MinecraftClient.getInstance().player.getBlockPos();
		visited.add(cell(o.getX(), o.getZ()));
		int tx = o.getX();
		int tz = o.getZ();
		for (int i = 0; i < 12; i++) {
			double a = rng.nextDouble() * Math.PI * 2.0;
			tx = o.getX() + (int) (Math.cos(a) * 64.0);
			tz = o.getZ() + (int) (Math.sin(a) * 64.0);
			if (!visited.contains(cell(tx, tz))) {
				break;
			}
		}
		runner.setGoal(new Goals.XZ(tx, tz));
	}

	@Override
	public Status tick() {
		if (!active) {
			pick();
			active = true;
		}
		Status s = runner.tick();
		if (s == Status.DONE) {
			failures = 0;
			pick();
		} else if (s == Status.FAILED) {
			if (++failures >= 6) {
				Chat.say("Explore: can't find a way forward.");
				return Status.FAILED;
			}
			pick();
		}
		return Status.RUNNING;
	}

	@Override
	public void cancel() {
		runner.stop();
	}
}
