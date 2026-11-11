package com.example.pathfinder;

import net.minecraft.client.MinecraftClient;

/** Drives the movement keys while a task is active. */
final class Input {
	private static final MinecraftClient mc = MinecraftClient.getInstance();
	private static boolean active;

	private Input() {}

	static void set(boolean forward, boolean jump, boolean sprint) {
		mc.options.forwardKey.setPressed(forward);
		mc.options.backKey.setPressed(false);
		mc.options.leftKey.setPressed(false);
		mc.options.rightKey.setPressed(false);
		mc.options.jumpKey.setPressed(jump);
		mc.options.sprintKey.setPressed(sprint);
		active = true;
	}

	static void release() {
		if (!active) {
			return;
		}
		mc.options.forwardKey.setPressed(false);
		mc.options.backKey.setPressed(false);
		mc.options.leftKey.setPressed(false);
		mc.options.rightKey.setPressed(false);
		mc.options.jumpKey.setPressed(false);
		mc.options.sprintKey.setPressed(false);
		active = false;
	}
}
