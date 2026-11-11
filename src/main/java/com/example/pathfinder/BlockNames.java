package com.example.pathfinder;

import net.minecraft.block.Block;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.HashSet;
import java.util.Set;

final class BlockNames {
	private BlockNames() {}

	/** "diamond" resolves to diamond_ore and deepslate_diamond_ore; full ids also work. */
	static Set<Block> resolve(String raw) {
		String n = raw.toLowerCase().replace("minecraft:", "");
		Set<Block> out = new HashSet<>();
		add(out, n);
		add(out, n + "_ore");
		add(out, "deepslate_" + n + "_ore");
		if (n.equals("debris")) {
			add(out, "ancient_debris");
		}
		if (n.equals("quartz")) {
			add(out, "nether_quartz_ore");
		}
		if (n.equals("gold")) {
			add(out, "nether_gold_ore");
		}
		return out;
	}

	private static void add(Set<Block> set, String path) {
		Identifier id = Identifier.tryParse("minecraft:" + path);
		if (id != null) {
			Registries.BLOCK.getOrEmpty(id).ifPresent(set::add);
		}
	}
}
