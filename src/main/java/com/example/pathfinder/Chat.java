package com.example.pathfinder;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

final class Chat {
	private Chat() {}

	private static void send(String s) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.player != null) {
			mc.player.sendMessage(Text.literal("\u00a79[Pathfinder] \u00a7f" + s), false);
		}
	}

	/** Progress messages, can be turned off with #set chat false. */
	static void say(String s) {
		if (Settings.chat) {
			send(s);
		}
	}

	/** Errors are always shown. */
	static void error(String s) {
		send("\u00a7c" + s);
	}
}
