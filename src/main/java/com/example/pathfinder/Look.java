package com.example.pathfinder;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Smooth camera rotation: eases toward the target and never turns faster than rotationSpeed per tick. */
final class Look {
	private static final MinecraftClient mc = MinecraftClient.getInstance();

	private Look() {}

	private static float ease(float d) {
		float a = Math.abs(d);
		if (a < 0.5f) {
			return d;
		}
		float step = Math.max(1.0f, a * (float) Settings.rotationSmoothing);
		step = Math.min(step, (float) Settings.rotationSpeed);
		step = Math.min(step, a);
		return Math.signum(d) * step;
	}

	/** Rotates toward the given yaw/pitch. Returns true if it was already within tol degrees. */
	static boolean rotate(float targetYaw, float targetPitch, double tol) {
		ClientPlayerEntity p = mc.player;
		float dy = MathHelper.wrapDegrees(targetYaw - p.getYaw());
		float dp = targetPitch - p.getPitch();
		p.setYaw(p.getYaw() + ease(dy));
		p.setPitch(MathHelper.clamp(p.getPitch() + ease(dp), -90.0f, 90.0f));
		return Math.abs(dy) <= tol && Math.abs(dp) <= tol;
	}

	static boolean toward(Vec3d target, double tol) {
		Vec3d e = mc.player.getEyePos();
		double dx = target.x - e.x;
		double dy = target.y - e.y;
		double dz = target.z - e.z;
		float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
		float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz)));
		return rotate(yaw, pitch, tol);
	}
}
