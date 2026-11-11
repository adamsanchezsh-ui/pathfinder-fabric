package com.example.pathfinder;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

final class Chat {
	private Chat() {}

	static void say(String s) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.player != null && Settings.chat) {
			mc.player.sendMessage(Text.literal("\u00a79[Pathfinder] \u00a7f" + s), false);
		}
	}
}
