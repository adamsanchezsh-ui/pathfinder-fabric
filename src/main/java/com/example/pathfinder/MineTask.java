package com.example.pathfinder;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.HashSet;
import java.util.Set;

final class MineTask implements Task {
	private enum Phase { FIND, APPROACH, MINE, PICKUP }

	private final Set<Block> targets;
	private final String label;
	private final int count;
	private final Set<BlockPos> bad = new HashSet<>();
	private final PathRunner runner = new PathRunner();
	private final Pickup pickup = new Pickup();
	private Phase phase = Phase.FIND;
	private BlockPos target;
	private int mined;
	private int ticks;

	MineTask(Set<Block> targets, String label, int count) {
		this.targets = targets;
		this.label = label;
		this.count = count;
	}

	private boolean isTarget(BlockState s) {
		return targets.contains(s.getBlock());
	}

	@Override
	public Status tick() {
		MinecraftClient mc = MinecraftClient.getInstance();
		switch (phase) {
			case FIND -> {
				target = null;
				for (BlockPos p : Scanner.find(this::isTarget, Settings.scanRadius)) {
					if (!bad.contains(p)) {
						target = p;
						break;
					}
				}
				if (target == null) {
					Chat.say("No " + label + " found in loaded chunks. Mined " + mined + ".");
					return mined > 0 ? Status.DONE : Status.FAILED;
				}
				runner.setGoal(new Goals.Near(target, Miner.REACH - 0.6));
				phase = Phase.APPROACH;
			}
			case APPROACH -> {
				if (!isTarget(Cells.state(target))) {
					runner.stop();
					phase = Phase.FIND;
					break;
				}
				Status s = runner.tick();
				if (s == Status.FAILED) {
					bad.add(target);
					runner.stop();
					phase = Phase.FIND;
				} else if (s == Status.DONE) {
					runner.stop();
					phase = Phase.MINE;
					ticks = 0;
				}
			}
			case MINE -> {
				if (!isTarget(Cells.state(target))) {
					mined++;
					Chat.say("Mined " + mined + (count > 0 ? "/" + count : ""));
					pickup.begin();
					phase = Phase.PICKUP;
					break;
				}
				if (++ticks > 600) {
					bad.add(target);
					phase = Phase.FIND;
					break;
				}
				if (mc.player.getEyePos().distanceTo(Vec3d.ofCenter(target)) > Miner.REACH) {
					runner.setGoal(new Goals.Near(target, Miner.REACH - 0.6));
					phase = Phase.APPROACH;
					break;
				}
				if (Miner.mine(target) == Miner.Result.FAIL) {
					bad.add(target);
					phase = Phase.FIND;
				}
			}
			case PICKUP -> {
				if (pickup.tick(target)) {
					if (count > 0 && mined >= count) {
						Chat.say("Done, mined " + mined + " " + label + ".");
						return Status.DONE;
					}
					phase = Phase.FIND;
				}
			}
		}
		return Status.RUNNING;
	}

	@Override
	public void cancel() {
		runner.stop();
	}
}
