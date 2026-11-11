package com.example.pathfinder;

interface Task {
	default void start() {}

	Status tick();

	default void cancel() {}
}
