package com.example.pathfinder;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.List;

/** Walks to dropped items near a position so they get picked up. */
final class Pickup {
	private final PathRunner runner = new PathRunner();
	private boolean started;
	private int ticks;
	private int wait;

	void begin() {
		started = false;
		ticks = 0;
		wait = 5;
		runner.stop();
	}

	/** Returns true when finished. */
	boolean tick(BlockPos around) {
		if (wait > 0) {
			wait--;
			return false;
		}
		if (++ticks > 80) {
			runner.stop();
			return true;
		}
		if (!started) {
			ItemEntity best = nearest(around);
			if (best == null) {
				return true;
			}
			runner.setGoal(new Goals.Near(best.getBlockPos(), 1.0, false));
			started = true;
		}
		Status s = runner.tick();
		if (s != Status.RUNNING) {
			runner.stop();
			return true;
		}
		return false;
	}

	private ItemEntity nearest(BlockPos around) {
		MinecraftClient mc = MinecraftClient.getInstance();
		Box box = new Box(around).expand(6.0);
		List<ItemEntity> items = mc.world.getEntitiesByClass(ItemEntity.class, box, e -> true);
		Vec3d pp = mc.player.getPos();
		ItemEntity best = null;
		double bd = Double.MAX_VALUE;
		for (ItemEntity e : items) {
			double d = e.squaredDistanceTo(pp);
			if (d < bd) {
				bd = d;
				best = e;
			}
		}
		return best;
	}
}
