package com.example.pathfinder;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;

final class FollowTask implements Task {
	private final String name;
	private final PathRunner runner = new PathRunner();
	private BlockPos lastGoal;
	private boolean warned;

	FollowTask(String name) {
		this.name = name;
	}

	@Override
	public Status tick() {
		MinecraftClient mc = MinecraftClient.getInstance();
		PlayerEntity target = null;
		for (PlayerEntity p : mc.world.getPlayers()) {
			if (p != mc.player && p.getName().getString().equalsIgnoreCase(name)) {
				target = p;
			}
		}
		if (target == null) {
			if (!warned) {
				Chat.say(name + " is not loaded nearby, waiting.");
				warned = true;
			}
			runner.stop();
			return Status.RUNNING;
		}
		warned = false;
		if (mc.player.distanceTo(target) < 3.5f) {
			runner.stop();
			lastGoal = null;
			return Status.RUNNING;
		}
		BlockPos tp = target.getBlockPos();
		if (lastGoal == null || lastGoal.getSquaredDistance(tp) > 9) {
			runner.setGoal(new Goals.Near(tp, 3.0, false));
			lastGoal = tp;
		}
		Status s = runner.tick();
		if (s != Status.RUNNING) {
			runner.stop();
			lastGoal = null;
		}
		return Status.RUNNING;
	}

	@Override
	public void cancel() {
		runner.stop();
	}
}
