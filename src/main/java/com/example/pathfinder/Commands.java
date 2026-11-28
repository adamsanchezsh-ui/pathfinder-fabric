package com.example.pathfinder;

import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;

final class Commands {
	private Commands() {}

	static void run(String line) {
		String[] t = line.trim().split(" +");
		if (t.length == 0 || t[0].isEmpty()) {
			help();
			return;
		}
		try {
			switch (t[0].toLowerCase()) {
				case "help" -> help();
				case "goto" -> gotoCmd(t);
				case "goal" -> goalCmd(t);
				case "path" -> {
					if (Controller.savedGoal == null) {
						Chat.say("No goal set. Use #goal first.");
					} else {
						Controller.start(new GotoTask(Controller.savedGoal));
					}
				}
				case "mine" -> mineCmd(t);
				case "follow" -> {
					if (t.length < 2) {
						Chat.say("Usage: #follow <player>");
					} else {
						Chat.say("Following " + t[1] + ".");
						Controller.start(new FollowTask(t[1]));
					}
				}
				case "tunnel" -> {
					int len = t.length > 1 ? Integer.parseInt(t[1]) : 10;
					Chat.say("Tunneling " + len + " blocks.");
					Controller.start(new TunnelTask(len));
				}
				case "thisway" -> thisWay(t);
				case "farm" -> {
					Chat.say("Farming nearby crops.");
					Controller.start(new FarmTask());
				}
				case "explore" -> {
					Chat.say("Exploring.");
					Controller.start(new ExploreTask());
				}
				case "cancel", "stop" -> {
					Controller.cancel();
					Chat.say("Stopped.");
				}
				case "pause" -> {
					Controller.paused = true;
					Chat.say("Paused.");
				}
				case "resume" -> {
					Controller.paused = false;
					Chat.say("Resumed.");
				}
				case "set" -> setCmd(t);
				default -> Chat.say("Unknown command. Try #help");
			}
		} catch (Exception e) {
			Chat.error("Error: " + e.getMessage());
		}
	}

	private static void help() {
		Chat.say("goto <x y z | x z | y>, goal [x y z], path, mine <block> [count], follow <player>");
		Chat.say("farm, tunnel [len], thisway <n>, explore, cancel, pause, resume, set [name] [value]");
	}

	private static int coord(String s, int base) {
		if (s.startsWith("~")) {
			return base + (s.length() > 1 ? Integer.parseInt(s.substring(1)) : 0);
		}
		return Integer.parseInt(s);
	}

	private static Goal parseGoal(String[] t, int from) {
		ClientPlayerEntity p = MinecraftClient.getInstance().player;
		BlockPos o = p.getBlockPos();
		int n = t.length - from;
		if (n == 3) {
			return new Goals.Exact(new BlockPos(coord(t[from], o.getX()), coord(t[from + 1], o.getY()), coord(t[from + 2], o.getZ())));
		}
		if (n == 2) {
			return new Goals.XZ(coord(t[from], o.getX()), coord(t[from + 1], o.getZ()));
		}
		if (n == 1) {
			return new Goals.Y(coord(t[from], o.getY()));
		}
		return null;
	}

	private static void gotoCmd(String[] t) {
		Goal g = parseGoal(t, 1);
		if (g == null) {
			Chat.say("Usage: #goto <x y z> | <x z> | <y>");
			return;
		}
		Controller.savedGoal = g;
		Chat.say("Going.");
		Controller.start(new GotoTask(g));
	}

	private static void goalCmd(String[] t) {
		Goal g = t.length == 1
				? new Goals.Exact(MinecraftClient.getInstance().player.getBlockPos())
				: parseGoal(t, 1);
		if (g == null) {
			Chat.say("Usage: #goal [x y z | x z | y]");
			return;
		}
		Controller.savedGoal = g;
		Chat.say("Goal set. Use #path to start.");
	}

	private static void mineCmd(String[] t) {
		if (t.length < 2) {
			Chat.say("Usage: #mine <block> [more blocks] [count]");
			return;
		}
		int end = t.length;
		int count = 0;
		if (t[end - 1].matches("[0-9]+")) {
			count = Integer.parseInt(t[end - 1]);
			end--;
		}
		Set<Block> blocks = new HashSet<>();
		StringBuilder label = new StringBuilder();
		for (int i = 1; i < end; i++) {
			blocks.addAll(BlockNames.resolve(t[i]));
			if (label.length() > 0) {
				label.append(", ");
			}
			label.append(t[i]);
		}
		if (blocks.isEmpty()) {
			Chat.say("Unknown block.");
			return;
		}
		Chat.say("Mining " + label + (count > 0 ? " x" + count : "") + ".");
		Controller.start(new MineTask(blocks, label.toString(), count));
	}

	private static void thisWay(String[] t) {
		int n = t.length > 1 ? Integer.parseInt(t[1]) : 30;
		ClientPlayerEntity p = MinecraftClient.getInstance().player;
		Direction d = p.getHorizontalFacing();
		BlockPos target = p.getBlockPos().offset(d, n);
		Goal g = new Goals.XZ(target.getX(), target.getZ());
		Controller.savedGoal = g;
		Chat.say("Going " + n + " blocks " + d.asString() + ".");
		Controller.start(new GotoTask(g));
	}

	private static void setCmd(String[] t) throws Exception {
		if (t.length == 1) {
			for (Field f : Settings.class.getFields()) {
				Chat.say(f.getName() + " = " + f.get(null));
			}
			return;
		}
		for (Field f : Settings.class.getFields()) {
			if (!f.getName().equalsIgnoreCase(t[1])) {
				continue;
			}
			if (t.length > 2) {
				Class<?> type = f.getType();
				if (type == boolean.class) {
					f.setBoolean(null, Boolean.parseBoolean(t[2]));
				} else if (type == int.class) {
					f.setInt(null, Integer.parseInt(t[2]));
				} else if (type == double.class) {
					f.setDouble(null, Double.parseDouble(t[2]));
				}
			}
			Chat.say(f.getName() + " = " + f.get(null));
			return;
		}
		Chat.say("Unknown setting. Use #set to list them.");
	}
}
