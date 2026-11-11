package com.example.pathfinder;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.HashSet;
import java.util.Set;

/** Harvests mature crops nearby and replants from the hotbar (wheat, carrots, potatoes, beetroot). */
final class FarmTask implements Task {
	private enum Phase { FIND, APPROACH, BREAK, REPLANT, PICKUP }

	private final Set<BlockPos> bad = new HashSet<>();
	private final PathRunner runner = new PathRunner();
	private final Pickup pickup = new Pickup();
	private Phase phase = Phase.FIND;
	private BlockPos target;
	private Block crop;
	private int ticks;
	private int harvested;

	private static boolean mature(BlockState s) {
		return s.getBlock() instanceof CropBlock c && c.isMature(s);
	}

	private static Item seedFor(Block b) {
		if (b == Blocks.WHEAT) {
			return Items.WHEAT_SEEDS;
		}
		if (b == Blocks.CARROTS) {
			return Items.CARROT;
		}
		if (b == Blocks.POTATOES) {
			return Items.POTATO;
		}
		if (b == Blocks.BEETROOTS) {
			return Items.BEETROOT_SEEDS;
		}
		return null;
	}

	@Override
	public Status tick() {
		MinecraftClient mc = MinecraftClient.getInstance();
		switch (phase) {
			case FIND -> {
				target = null;
				for (BlockPos p : Scanner.find(FarmTask::mature, 3)) {
					if (!bad.contains(p)) {
						target = p;
						break;
					}
				}
				if (target == null) {
					Chat.say("Farm: nothing left to harvest (" + harvested + " harvested).");
					return Status.DONE;
				}
				crop = Cells.state(target).getBlock();
				runner.setGoal(new Goals.Near(target, Miner.REACH - 0.6));
				phase = Phase.APPROACH;
			}
			case APPROACH -> {
				Status s = runner.tick();
				if (s == Status.FAILED) {
					bad.add(target);
					runner.stop();
					phase = Phase.FIND;
				} else if (s == Status.DONE) {
					runner.stop();
					phase = Phase.BREAK;
					ticks = 0;
				}
			}
			case BREAK -> {
				if (!mature(Cells.state(target))) {
					harvested++;
					phase = Phase.REPLANT;
					ticks = 0;
					break;
				}
				if (++ticks > 300) {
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
			case REPLANT -> {
				if (!Cells.state(target).isAir() && ++ticks < 10) {
					break;
				}
				Item seed = seedFor(crop);
				BlockPos farmland = target.down();
				int slot = -1;
				if (seed != null && Cells.state(target).isAir() && Cells.state(farmland).isOf(Blocks.FARMLAND)) {
					for (int i = 0; i < 9; i++) {
						if (mc.player.getInventory().getStack(i).isOf(seed)) {
							slot = i;
							break;
						}
					}
				}
				if (slot < 0) {
					pickup.begin();
					phase = Phase.PICKUP;
					break;
				}
				Vec3d top = new Vec3d(target.getX() + 0.5, target.getY(), target.getZ() + 0.5);
				if (!Look.toward(top, 6.0) && ++ticks < 60) {
					break;
				}
				mc.player.getInventory().selectedSlot = slot;
				BlockHitResult hit = new BlockHitResult(top, Direction.UP, farmland, false);
				mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
				mc.player.swingHand(Hand.MAIN_HAND);
				pickup.begin();
				phase = Phase.PICKUP;
			}
			case PICKUP -> {
				if (pickup.tick(target)) {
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
