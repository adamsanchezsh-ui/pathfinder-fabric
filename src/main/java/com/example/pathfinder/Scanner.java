package com.example.pathfinder;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

/** Finds blocks in loaded chunks, nearest chunks first. Skips sections that cannot contain a match. */
final class Scanner {
	private static final int MAX_RESULTS = 20000;

	private Scanner() {}

	private static double sq(BlockPos b, Vec3d p) {
		double dx = b.getX() + 0.5 - p.x;
		double dy = b.getY() + 0.5 - p.y;
		double dz = b.getZ() + 0.5 - p.z;
		return dx * dx + dy * dy + dz * dz;
	}

	static List<BlockPos> find(Predicate<BlockState> pred, int radiusChunks) {
		MinecraftClient mc = MinecraftClient.getInstance();
		ClientPlayerEntity p = mc.player;
		int r = Math.min(radiusChunks, mc.options.getClampedViewDistance());
		ChunkPos c = p.getChunkPos();

		List<int[]> offsets = new ArrayList<>();
		for (int cx = -r; cx <= r; cx++) {
			for (int cz = -r; cz <= r; cz++) {
				offsets.add(new int[]{cx, cz});
			}
		}
		offsets.sort(Comparator.comparingInt(o -> o[0] * o[0] + o[1] * o[1]));

		List<BlockPos> out = new ArrayList<>();
		for (int[] o : offsets) {
			if (out.size() >= MAX_RESULTS) {
				break;
			}
			WorldChunk chunk = mc.world.getChunkManager().getWorldChunk(c.x + o[0], c.z + o[1]);
			if (chunk == null) {
				continue;
			}
			int sx = chunk.getPos().getStartX();
			int sz = chunk.getPos().getStartZ();
			ChunkSection[] sections = chunk.getSectionArray();
			for (int i = 0; i < sections.length; i++) {
				ChunkSection sec = sections[i];
				if (sec == null || sec.isEmpty() || !sec.hasAny(pred)) {
					continue;
				}
				int baseY = (chunk.getBottomSectionCoord() + i) << 4;
				for (int x = 0; x < 16; x++) {
					for (int y = 0; y < 16; y++) {
						for (int z = 0; z < 16; z++) {
							if (pred.test(sec.getBlockState(x, y, z))) {
								out.add(new BlockPos(sx + x, baseY + y, sz + z));
							}
						}
					}
				}
			}
		}
		Vec3d pp = p.getPos();
		out.sort(Comparator.comparingDouble(b -> sq(b, pp)));
		return out;
	}
}
