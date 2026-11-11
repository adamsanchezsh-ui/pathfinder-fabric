package com.example.pathfinder;

import java.util.List;

record Path(List<Step> steps, boolean complete) {}
