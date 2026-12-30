# Changelog of 26.1.2

Write changes under `[Unreleased]`. The publish workflow raises `mod_version` and renames that section to the new version.

## [Unreleased]

### Added
- The mod has an icon in the mod list
- `/atl process_dump` makes the report of a heap dump that has none, for example when the game was closed before `/atl find_leaks` was done. It takes the path of any `.hprof` file

### Changed
- `/atl find_leaks` blames fewer and more exact references, looks for what holds servers first, then players, levels and chunks, and shows why an entity was removed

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
