# Leak test driver

A dev-only mod that plays through a modpack so that `/atl find_leaks` has something to find. It visits every dimension,
summons every entity, places every block that has a block entity and opens its menu, leaves the world, joins again and
runs `/atl find_leaks delete_dump`. It is not part of the released AllTheLeaks jar.

It only touches the world it created itself, `atl-leaktest`, which it recognises by a marker file.

## Use

- In a modpack: build it with `gradlew :26.1.2:leaktestJar` and put `build/leaktest/atlleaktest-*.jar` into `mods`, next
  to AllTheLeaks.
- In a dev run: `gradlew :26.1.2:runClient -PleakTest`, with `-PdevMods=minimal` for a quick start.

| Command | |
|---|---|
| `/atltest run` | Leaves the current world and runs the whole test |
| `/atltest skip` | Ends the current pass of blocks or entities |
| `/atltest abort` | Stops |

The same works from outside, also at the title screen: write the steps to `atltest.txt` in the game directory, one on each
line. `run`, `skip` and `abort` are steps too, the others are in `LeakTest#run`. For example `blocks 0-300 ae2:.*` tests
the first 300 blocks without those of AE2.

What it does is in the log, search for `AtlLeakTest`.

## Blocks and entities that break the test

Some crash the game when a command places them. When the game ends during a test, the next pass adds the one that was
tested to `atltest-skip.txt` in the game directory, which has one regex on each line. Remove it there if it was not the
culprit, such as after the game was killed.
