# Pathfinder (Fabric 1.21.1)

Client-side pathfinding and automation controlled with `#` chat commands. Written from scratch as a companion to [test-client-fabric](https://github.com/adamsanchezsh-ui/test-client-fabric).

Movement is deliberately calm: no sprinting by default, and the camera turns smoothly instead of snapping. Both are adjustable.

> Use only on your own server or where you have permission.

## Commands

Type these in chat (messages starting with `#` are handled locally and never sent to the server).

| Command | What it does |
|---|---|
| `#goto <x> <y> <z>` / `<x> <z>` / `<y>` | Walk to coordinates (`~` = relative to you) |
| `#goal [x y z]` then `#path` | Set a goal (no args = your position), then start walking |
| `#mine <block> [count]` | Find and mine the block (`diamond`, `iron`, `coal`, `debris`, ...) |
| `#follow <player>` | Follow a player |
| `#farm` | Harvest mature crops nearby and replant from your hotbar |
| `#tunnel [length]` | Dig a 1x2 tunnel in the direction you face |
| `#thisway <blocks>` | Walk that far in the direction you face |
| `#explore` | Wander to unvisited areas |
| `#cancel` / `#stop` | Stop whatever is running |
| `#pause` / `#resume` | Pause and resume |
| `#set [name] [value]` | List or change settings |

## Settings

| Name | Default | Meaning |
|---|---|---|
| `allowBreak` | true | Path may dig through blocks |
| `sprint` | false | Sprint while walking |
| `rotationSpeed` | 10.0 | Max camera turn per tick (degrees) |
| `rotationSmoothing` | 0.25 | Fraction of the remaining angle turned each tick |
| `maxSearchNodes` | 15000 | A* node limit per search |
| `maxFall` | 3 | Max blocks to drop |
| `maxSearchMillis` | 40 | Time limit per path search (ms), keeps the game smooth |
| `breakDelay` | 2 | Pause (ticks) after breaking a path block |
| `scanRadius` | 6 | Chunk radius for `mine` / `farm` |
| `chat` | true | Progress messages |

For slower, calmer movement: `#set rotationSpeed 4` and `#set rotationSmoothing 0.15`.

## Not implemented yet

Placing blocks (bridging/pillaring), swimming, parkour jumps, ladders, building schematics, fishing.

## Build

Push to GitHub, open Actions, then **build**, then download the `pathfinder-jar` artifact. Locally: JDK 21 + Gradle 8.10+, `gradle build`. Needs Fabric Loader 0.16+ and Fabric API for 1.21.1.
