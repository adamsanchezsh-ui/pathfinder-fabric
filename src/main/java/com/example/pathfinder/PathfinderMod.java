package com.example.pathfinder;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.MinecraftClient;

public class PathfinderMod implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientSendMessageEvents.ALLOW_CHAT.register(message -> {
			if (message.startsWith("#")) {
				MinecraftClient.getInstance().inGameHud.getChatHud().addToMessageHistory(message);
				Commands.run(message.substring(1));
				return false;
			}
			return true;
		});
		ClientTickEvents.END_CLIENT_TICK.register(client -> Controller.tick());
	}
}
