package com.example.pathfinder;

import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/** A* over standing positions. Moves: walk, diagonal, ascend 1, descend up to maxFall, dig through / down. */
final class AStar {
	private static final int[][] CARD = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
	private static final int[][] DIAG = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

	private AStar() {}

	private static final class Node {
		final BlockPos pos;
		final Node parent;
		final double g;
		final double f;
		final List<BlockPos> breaks;
		boolean closed;

		Node(BlockPos pos, Node parent, double g, double f, List<BlockPos> breaks) {
			this.pos = pos;
			this.parent = parent;
			this.g = g;
			this.f = f;
			this.breaks = breaks;
		}
	}

	private record Move(BlockPos to, double cost, List<BlockPos> breaks) {}

	static Path search(BlockPos start, Goal goal, int maxNodes, boolean dig) {
		PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingDouble((Node n) -> n.f));
		Map<Long, Node> nodes = new HashMap<>();
		double h0 = goal.heuristic(start);
		Node s = new Node(start, null, 0.0, h0, List.of());
		nodes.put(start.asLong(), s);
		open.add(s);
		Node best = s;
		double bestH = h0;
		int expanded = 0;
		long deadline = System.nanoTime() + Settings.maxSearchMillis * 1_000_000L;

		while (!open.isEmpty() && expanded < maxNodes) {
			if ((expanded & 127) == 127 && System.nanoTime() > deadline) {
				break;
			}
			Node cur = open.poll();
			if (cur.closed) {
				continue;
			}
			cur.closed = true;
			expanded++;
			if (goal.isAt(cur.pos)) {
				return build(cur, true);
			}
			double h = goal.heuristic(cur.pos);
			if (h < bestH) {
				bestH = h;
				best = cur;
			}
			for (Move m : expand(cur.pos, dig)) {
				long key = m.to().asLong();
				double g = cur.g + m.cost();
				Node ex = nodes.get(key);
				if (ex != null && g >= ex.g) {
					continue;
				}
				if (ex != null) {
					ex.closed = true;
				}
				Node n = new Node(m.to(), cur, g, g + goal.heuristic(m.to()), m.breaks());
				nodes.put(key, n);
				open.add(n);
			}
		}
		return build(best, false);
	}

	private static Path build(Node end, boolean complete) {
		LinkedList<Step> rev = new LinkedList<>();
		for (Node n = end; n.parent != null; n = n.parent) {
			rev.addFirst(new Step(n.pos, n.breaks));
		}
		return new Path(new ArrayList<>(rev), complete);
	}

	/** Returns the extra cost of clearing the cells, or -1 if impossible. Breakable cells are added to breaks. */
	private static double clear(List<BlockPos> cells, boolean dig, List<BlockPos> breaks) {
		double extra = 0.0;
		for (BlockPos c : cells) {
			if (Cells.passable(c)) {
				continue;
			}
			if (dig && Cells.breakable(c)) {
				breaks.add(c);
				extra += Cells.breakCost(c);
			} else {
				return -1.0;
			}
		}
		return extra;
	}

	private static List<Move> expand(BlockPos p, boolean dig) {
		List<Move> out = new ArrayList<>(12);

		for (int[] d : CARD) {
			BlockPos side = p.add(d[0], 0, d[1]);

			// walk on the same level, or drop down
			List<BlockPos> b = new ArrayList<>();
			double e = clear(List.of(side, side.up()), dig, b);
			if (e >= 0) {
				if (Cells.solidGround(side.down())) {
					out.add(new Move(side, 1.0 + e, b));
				} else {
					for (int k = 1; k <= Settings.maxFall; k++) {
						BlockPos col = side.down(k);
						if (!Cells.passable(col)) {
							break;
						}
						if (Cells.solidGround(col.down())) {
							out.add(new Move(col, 1.0 + 0.5 * k + e, b));
							break;
						}
					}
				}
			}

			// step up one block
			BlockPos up = side.up();
			if (Cells.solidGround(side)) {
				List<BlockPos> b2 = new ArrayList<>();
				double e2 = clear(List.of(p.up(2), up, up.up()), dig, b2);
				if (e2 >= 0) {
					out.add(new Move(up, 2.0 + e2, b2));
				}
			}
		}

		for (int[] d : DIAG) {
			BlockPos t = p.add(d[0], 0, d[1]);
			BlockPos s1 = p.add(d[0], 0, 0);
			BlockPos s2 = p.add(0, 0, d[1]);
			if (Cells.passable(t) && Cells.passable(t.up()) && Cells.solidGround(t.down())
					&& Cells.passable(s1) && Cells.passable(s1.up())
					&& Cells.passable(s2) && Cells.passable(s2.up())) {
				out.add(new Move(t, 1.4142, List.of()));
			}
		}

		if (dig) {
			BlockPos below = p.down();
			if (Cells.breakable(below) && Cells.solidGround(p.down(2))) {
				List<BlockPos> b = new ArrayList<>();
				b.add(below);
				out.add(new Move(below, 1.0 + Cells.breakCost(below), b));
			}
		}
		return out;
	}
}
