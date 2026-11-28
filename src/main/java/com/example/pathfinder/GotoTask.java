package com.example.pathfinder;

final class GotoTask implements Task {
	private final Goal goal;
	private final PathRunner runner = new PathRunner();

	GotoTask(Goal goal) {
		this.goal = goal;
	}

	@Override
	public void start() {
		runner.setGoal(goal);
	}

	@Override
	public Status tick() {
		Status s = runner.tick();
		if (s == Status.DONE) {
			Chat.say("Arrived.");
		} else if (s == Status.FAILED) {
			Chat.error("No path found, or I got stuck.");
		}
		return s;
	}

	@Override
	public void cancel() {
		runner.stop();
	}
}
