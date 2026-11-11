package com.example.pathfinder;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;

/** Plans a path to a goal, walks it, and replans when it is partial or something goes wrong. */
final class PathRunner {
	private final PathExecutor exec = new PathExecutor();
	private Goal goal;
	private Path path;
	private BlockPos lastPlan;
	private int stalled;

	void setGoal(Goal g) {
		goal = g;
		path = null;
		lastPlan = null;
		stalled = 0;
		exec.stop();
	}

	void stop() {
		goal = null;
		path = null;
		exec.stop();
	}

	Status tick() {
		if (goal == null) {
			return Status.DONE;
		}
		BlockPos feet = MinecraftClient.getInstance().player.getBlockPos();
		if (goal.isAt(feet)) {
			exec.stop();
			return Status.DONE;
		}
		if (path == null) {
			if (lastPlan != null && feet.getSquaredDistance(lastPlan) < 4) {
				stalled++;
			} else {
				stalled = 0;
			}
			if (stalled >= 4) {
				exec.stop();
				return Status.FAILED;
			}
			lastPlan = feet;
			path = AStar.search(feet, goal, Settings.maxSearchNodes, Settings.allowBreak);
			if (path.steps().isEmpty()) {
				exec.stop();
				return Status.FAILED;
			}
			exec.set(path);
		}
		Status s = exec.tick();
		if (s == Status.RUNNING) {
			return Status.RUNNING;
		}
		boolean complete = path.complete();
		path = null;
		if (s == Status.DONE && complete) {
			exec.stop();
			return Status.DONE;
		}
		return Status.RUNNING;
	}
}
