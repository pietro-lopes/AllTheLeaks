# Changelog of 26.1.2

Write changes under `[Unreleased]`. The publish workflow raises `mod_version` and renames that section to the new version.

## [Unreleased]

### Changed
- The report of `/atl find_leaks` tells more about what a `ThreadLocal` holds: the thread, the field that keeps the `ThreadLocal`, and the mod that makes its values

## 1.2.0

### Added
- A screen to search for leaks without commands: the Config button of All The Leaks in the mod list opens it, also from the main menu. It checks for leaks, runs `/atl find_leaks` with checkboxes for its options, opens or copies the last report, and changes the settings. Toasts tell when something is done
- `mainMenuButton` in the config adds a button for that screen to the main menu. It is off by default
- `disableAllFixes` in the config turns off every leak fix, to compare the game with and without them. The report of `/atl find_leaks` says so
- `clearJeiPluginFields` in the config clears what the plugins of other mods keep of JEI when it stops, for example after leaving a world, and the recipe categories that JEI keeps itself. It is off by default. It also turns on the fix for Inventory Tweaks
- `/atl force_refresh` and `/atl find_leaks` also find old recipe managers, loot tables, commands and resource managers after `/reload`, closed connections, and what is left of JEI after it has stopped
- A warning in the log, with the cause, when the resources are loaded again while the game starts. This makes the start slower

### Changed
- `/atl force_refresh` and `/atl find_leaks` clear what mods only keep for a while and release by themselves, so that it no longer shows up as a leak. For now these are the packets in the network statistics of Connectivity, its own commands start from zero after it
- The report of `/atl find_leaks` also shows the mod that declares a field, when a class of another mod inherits it
- When the report of `/atl find_leaks` can't be uploaded, the message links to the website, where the file can be uploaded by hand
- The report of `/atl find_leaks` blames the mod that holds a part of JEI, and not JEI itself or its list of plugins
- The lists of leaks show nested classes with the name of the outer one

### Fixed
- Client chunks that are left behind by a teleport or a lower render distance are tracked too, their leaks were never shown
- Client chunks and block entities left behind by a teleport or a lower render distance, held by Minecraft, NeoForge and mods such as Nature's Aura, Ender IO and Immersive Engineering ([NeoForge #3902](https://github.com/neoforged/NeoForge/issues/3902))
- The player who runs `/atl find_leaks` is no longer held until the search ends

## 1.1.0

### Added
- The mod has an icon in the mod list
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
- Memory leaks of Easy Villagers with Entity Texture Features, and EvilCraft (Cyclops Core)

## 1.0.0

First release for 26.1.2.

### Fixed
- Memory leaks of Minecraft and NeoForge
- Memory leaks found in FTB Evolution 2: Collective, DimStorage, Easy NPC, Fusion, Jade, KubeJS, Logistics Networks, Mutant Monsters, NeoSync, Nodeworks, Patchouli, SG Economy API, Sophisticated Inventory Interactions, Structurify, Witchery and JAWR: Forbidden Magic
- Memory leaks found in All the Mods 11: Easy Villagers, Ice and Fire Community Edition, Jonn's Trophies and Witchery
- Memory leaks of other mods: Bad Packets, The Bumblezone, Oritech, Reliquary Reincarnations and Serene Seasons

### Added
- `/atl find_leaks` takes a heap dump and reports what is holding the leaked objects, with a link to share the report. It asks to confirm when the freeze could disconnect players
- `/atl upload_report` uploads an earlier report again
- `/atl prune_dumps` deletes the heap dumps that `/atl find_leaks` kept
- `skipMods` in the config skips the fixes of the listed mods, for example `"skipMods": ["jade"]`
