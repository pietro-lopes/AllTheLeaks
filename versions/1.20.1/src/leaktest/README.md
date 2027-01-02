# Leak test driver

A dev-only mod that plays through a modpack so that `/atl find_leaks` has something to find. It visits every dimension,
summons every entity, places every block that has a block entity and opens its menu, opens every recipe category of JEI,
leaves the world, joins again, teleports far away a few times and runs `/atl find_leaks delete_dump`. It is not part of the released AllTheLeaks jar.

It only touches the world it created itself, `atl-leaktest`, which it recognises by a marker file.

## Use

- In a modpack: build it with `gradlew :1.20.1:reobfLeaktestJar` and put `build/leaktest/atlleaktest-*.jar` into `mods`, next
  to AllTheLeaks.
- In a dev run: `gradlew :1.20.1:runClient -PleakTest`, with `-PdevMods=minimal` for a quick start.

| Command | |
|---|---|
| `/atltest run` | Leaves the current world and runs the whole test |
| `/atltest skip` | Ends the current pass of blocks or entities |
| `/atltest abort` | Stops |

The same works from outside, also at the title screen: write the steps to `atltest.txt` in the game directory, one on each
line. `run`, `skip` and `abort` are steps too, the others are in `LeakTest#run`. For example `blocks 0-300 ae2:.*` tests
the first 300 blocks without those of AE2.

`trigger` with `bandwidthoptimizer`, `cigarettes`, `citadel`, `citadel_book`, `connectivity`, `corpse`, `crawlondemand`, `customnpcs`, `customnpcs_moved`, `diegesis`, `discord_chat_mod`, `dynamictrees`, `easy_mob_farm`, `eclipticseasons`, `eclipticseasons_voxycompact`, `enhancedblockentities`, `epicfight`, `hexal`, `hexal_links`, `hexcasting`, `iceandfire`, `iceandfire_path`, `immersiveparticles`, `irons_spellbooks`, `jei`, `legendarytooltips`, `munch`, `palladium`, `palladium_geckolib`, `prefab`, `presencefootsteps`, `punchy`, `questlog`, `smart_particles`, `sounds`, `townstead`, `treeharvester`, `voxyworldgenv2` or `xaeroworldmap` does what needs special input in those mods, and
`trigger held` logs what the tested mods hold at that moment. `settle` waits until a slow server has caught up.

It lowers the graphics settings to use less memory, and puts `options.txt` back when the game closes. After a crash, the
original is still in `atltest-options.txt` and is put back the next time.

What it does is in the log, search for `AtlLeakTest`.

## Things that break the test

Some blocks and entities crash the game when a command places them. So the first run in a pack scouts it: everything that
passes is written down, and when the game crashes, hangs or leaves the world, the culprit is skipped from then on.
Start the game again and the test goes on by itself with what is left.

Two things save restarts here, both only in the test world: Forge removes entities and blocks that crash when they tick
(`removeErroringEntities` and `removeErroringBlockEntities` in its server config), and other errors in the tick of a
dimension are logged as `SERVER ERROR` instead of stopping the server.

When the scouting reaches the end after a crash, everything that passed is tested again in one go before the search. Later
runs do only that.

These files are in the game directory:

| File | |
|---|---|
| `atltest-skip.txt` | What is skipped, also blocks that could not be placed twice. One regex on each line. Remove a line that was not the culprit, such as after the game was killed. |
| `atltest-passed.txt` | What passed so far, or that the scouting is done. Delete it to scout the pack again, such as after an update. |
| `atltest-current.txt` | What is tested right now. When it is there at the start, the test goes on. Delete it to prevent that. |

The game does not start again by itself. To run a whole pack unattended, start it in a loop for as long as
`atltest-current.txt` is there after it ended.
