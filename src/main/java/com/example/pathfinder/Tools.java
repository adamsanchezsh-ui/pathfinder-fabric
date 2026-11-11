package com.example.pathfinder;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerInventory;

final class Tools {
	private Tools() {}

	static void selectBest(BlockState state) {
		PlayerInventory inv = MinecraftClient.getInstance().player.getInventory();
		int best = inv.selectedSlot;
		float bestSpeed = inv.getStack(best).getMiningSpeedMultiplier(state);
		for (int i = 0; i < 9; i++) {
			float s = inv.getStack(i).getMiningSpeedMultiplier(state);
			if (s > bestSpeed) {
				bestSpeed = s;
				best = i;
			}
		}
		inv.selectedSlot = best;
	}
}
