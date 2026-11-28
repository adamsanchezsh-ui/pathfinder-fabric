package com.example.pathfinder;

import net.minecraft.client.MinecraftClient;

final class Controller {
	static Task current;
	static boolean paused;
	static Goal savedGoal;

	private Controller() {}

	static void start(Task t) {
		cancel();
		current = t;
		paused = false;
		t.start();
	}

	static void cancel() {
		if (current != null) {
			current.cancel();
			current = null;
		}
		Input.release();
	}

	static void tick() {
		if (current == null) {
			return;
		}
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.player == null || mc.world == null) {
			current = null;
			return;
		}
		if (paused) {
			Input.release();
			return;
		}
		try {
			Status s = current.tick();
			if (s != Status.RUNNING) {
				cancel();
			}
		} catch (Exception e) {
			Chat.error("Error: " + e);
			cancel();
		}
	}
}
