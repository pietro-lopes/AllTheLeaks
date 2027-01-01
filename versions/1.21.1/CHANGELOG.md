# Changelog of 1.21.1

Write changes under `[Unreleased]`. The publish workflow raises `modVersion` and renames that section to the new version.

## [Unreleased]

### Changed
- The report of `/atl find_leaks` tells more about what a `ThreadLocal` holds: the thread, the field that keeps the `ThreadLocal`, and the mod that makes its values

### Fixed
- The errors of Ingredient Dedupe with the ore hammers of AllTheOres, which could disable a part of JEI ([#118](https://github.com/pietro-lopes/AllTheLeaks/issues/118))
- Players that left the world or respawned, held by Fairy Lights
- Players and other entities held by the last hit that the Extendo Grip of Create remembers ([Create #10070](https://github.com/Creators-of-Create/Create/issues/10070))
- Old client levels held by EMF Compat Core
- Mobs in the test level of Supplementaries, held by Adaptive Performance Tweaks
- The last singleplayer world, which stayed in memory after joining a multiplayer server, held by Chunky, Copycats+, Discord Chat Mod, Item Interactions, Neruina, Radical Cobblemon Trainers, Reliable EMI, Simple Voice Chat, Spice of Life: Berry Edition, Xaero's Minimap and Xaero's World Map

## 2.2.0

### Fixed
- The JEI recipes of MineColonies are no longer missing after leaving a world and joining again. All The Leaks removed the listener that newer versions of MineColonies only add once
- Client chunks that are left behind by a teleport or a lower render distance are tracked too, their leaks were never shown
- Client chunks and block entities left behind by a teleport or a lower render distance, held by Minecraft, NeoForge and mods such as Nature's Aura, Ender IO and Immersive Engineering ([NeoForge #3902](https://github.com/neoforged/NeoForge/issues/3902))
- Memory leaks of Adaptive Nemesis, Applied Construction Sticks ([#4](https://github.com/benbenlaw/Applied-Construction-Sticks/issues/4)), Cold Sweat, Dimension Stacking, Diorama, Fauna Engine (Book of Dragons), Hephaestus Tools ([#35](https://github.com/titammods/hephaestustools/issues/35)), Immersive Vehicles, Iron's Spells 'n Spellbooks, JEI, Loconautics, Naturalist, Pollution of the Realms, Presence Footsteps, Vaskar's Remains, Xaero's Minimap and Xaero's World Map
- Unloaded chunks held by the chunk builders of Sodium ([Sodium #4081](https://github.com/CaffeineMC/sodium/issues/4081))
- Unloaded chunks with game event listeners held by Lithium, 2.1.0 only fixed a part of them ([Lithium #783](https://github.com/CaffeineMC/lithium/issues/783))
- Players that left the server, held by Sophisticated Core when they wear a backpack with Accessories
- Players that left the server, held by Radical Cobblemon Trainers
- Players and other entities that left the level, held by Immersive Vehicles, Jade and Vaskar's Remains
- Old client levels held by the spore balls of Bosses of Mass Destruction
- Old servers held by the chunk that BetterF3 shows
- Old client levels held by the contraptions of Create 6.0.10, before only the versions up to 6.0.9 were fixed ([Create #9858](https://github.com/Creators-of-Create/Create/issues/9858))
- Old client levels held by Waves 1.6, before only 1.6.1 was fixed
- Players that died or left the server, held by the augmenter of Oritech ([Oritech #895](https://github.com/Rearth/Oritech/issues/895))
- Players that left the world, held by the immolate effect of Iron's Spells 'n Spellbooks ([#1325](https://github.com/iron431/irons-spells-n-spellbooks/issues/1325))
- The other fixes of Iron's Spells 'n Spellbooks are not used with 4.0.0 and newer, which changed the code that they are for
- Old client levels and entities held by the animation variables of GeckoLib, also when another mod sets them. Only their numbers are kept after each frame
- Old client levels and players held by Create: Aeronautics, Simulated and Sable, and by their addons Deep Seas and Gadgets & Gizmos
- Old client levels of Ponder scenes held by Create, Create: Connected and Dashpanels
- Players that left the level, held by Jade Addons after looking at a contraption of Create
- The player who runs `/atl find_leaks` is no longer held until the search ends
- Old players held by Ars Affinity 1.0.3 and newer after a respawn or after leaving a server, before only the versions up to 1.0.2 were fixed ([#40](https://github.com/zeroregard/Ars-Affinity/issues/40))
- Old players held by Celestisynth, Create: Pocket Sized and Tidy Pockets, and players that left the server held by Celestisynth
- Old client levels held by Create: Pocket Sized, Juicy Chests, The Awakening and the docking connectors of Simulated
- Entities that left the level, held by the renderers when Olympus! or The Awakening is installed
- Old levels held by Pym and Knight Lib, and old client levels held by the JEI recipes of Knight Lib and by the JEI plugin of Reactive

### Added
- A screen to search for leaks without commands: the Config button of All The Leaks in the mod list opens it, also from the main menu. It checks for leaks, runs `/atl find_leaks` with checkboxes for its options, opens or copies the last report, and changes the settings. Toasts tell when something is done
- `mainMenuButton` in the config adds a button for that screen to the main menu. It is off by default
- `disableAllFixes` in the config turns off every leak fix, to compare the game with and without them. The report of `/atl find_leaks` says so
- `clearJeiPluginFields` in the config clears what the plugins of other mods keep of JEI when it stops, for example after leaving a world, and the recipe categories that JEI keeps itself. It is off by default. It also turns on the fixes for Inventory Tweaks, Loconautics and Zeta (Quark)
- `/atl force_refresh` and `/atl find_leaks` also find old recipe managers, loot tables, commands and resource managers after `/reload`, closed connections, and what is left of JEI after it has stopped
- A warning in the log, with the cause, when the resources are loaded again while the game starts. This makes the start slower

### Changed
- `/atl force_refresh` and `/atl find_leaks` clear what mods only keep for a while and release by themselves, so that it no longer shows up as a leak. For now these are the packets in the network statistics of Connectivity, its own commands start from zero after it
- The report of `/atl find_leaks` also shows the mod that declares a field, when a class of another mod inherits it
- When the report of `/atl find_leaks` can't be uploaded, the message links to the website, where the file can be uploaded by hand
- The report of `/atl find_leaks` blames the mod that holds a part of JEI, and not JEI itself or its list of plugins
- The lists of leaks show nested classes with the name of the outer one

## 2.1.0

### Added
- `/atl process_dump` makes the report of a heap dump that has none, for example when the game was closed before `/atl find_leaks` was done. It takes the path of any `.hprof` file. After `/atl dominators` it makes a report that has both the leaks and the dominators of the same heap dump
- `/atl dominators` shows what uses the memory of a heap dump, leaked or not: the biggest objects, and how much each mod and class keeps in memory. The next one in the same session compares with it, and `/atl find_leaks` adds the last one to its report. It also shows how much the leaked objects in that heap dump keep. It also works without the game: `java -Xmx6g -jar heapleaks-<version>.jar dominators <dump>`, with the jar from `META-INF/jarjar`
- `/atl find_leaks dominators` finds the leaks and what uses the memory with one heap dump, and puts both into one report. It works with `force` and `delete_dump` too
- `/atl find_leaks force` takes the heap dump and makes the report also when nothing leaked

### Changed
- The messages in chat can be translated, and there is a Brazilian Portuguese translation. Files are shown relative to the game folder
- `/atl find_leaks` blames fewer and more exact references, looks for what holds servers first, then players, levels and chunks. It shows why an entity was removed, and blames what still holds it instead of the entity
- `/atl find_leaks` shows how much memory the leaked objects keep, in total and for each leaked class. Nothing is counted twice
- The report of `/atl find_leaks` lists the events that happened before the heap dump, such as world joins, player clones and server stops
- The report of `/atl find_leaks` has its class histogram in a group of its own, at the end
- The report of `/atl find_leaks` shows the name and version of the modpack, when it has Better Compatibility Checker

### Fixed
- Memory leaks of Alex's Mobs (Citadel), Aquamirae, Cobblemon and Nature's Aura
- The level held by the multiblock previews of Modonomicon
- Unloaded chunks held by Lithium when a mod still adds a game event listener to them, the listeners of the chunk that was loaded again stopped working too

## 2.0.0

### Added
- `/atl find_leaks` takes a heap dump and reports what is holding the leaked objects, with a link to share the report. It asks to confirm when the freeze could disconnect players
- `/atl upload_report` uploads an earlier report again
- `/atl prune_dumps` deletes the heap dumps that `/atl find_leaks` kept
- `heapDumpDirectory` in the config puts the heap dumps in another folder
- `skipMods` in the config skips the fixes of the listed mods, for example `"skipMods": ["create"]`
- `verbose` in the config shows module names in the leak summaries, they are now hidden by default

### Fixed
- Memory leaks of Aaron, Actually Additions, Aquamirae, Ars Nouveau, Biolith, BlockUI, Blueprint, Bosses of Mass Destruction, The Bumblezone, Cataclysm, Charta, Cobblemon, Cult of Azazel, Draconic Evolution, Dragon Mounts Remastered, EMI Loot, GeOre Nouveau, Ice and Fire, Logistics Networks, Modonomicon, Mowzie's Mobs, Oritech, PKG Badges, Quark, Radical Cobblemon Trainers, Spectrum, TFMG, Tropicraft, Upgrade Aquatic, Vampirism, Vanilla Backport and Weaver's Paradise
- Old client levels held by item stacks, the Ender Dragon model and Flywheel, also without Embeddium
