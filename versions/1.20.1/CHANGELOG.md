# Changelog of 1.20.1

Write changes under `[Unreleased]`. The publish workflow raises `modVersion` and renames that section to the new version.

## [Unreleased]

### Added
- The debug screen shows the memory that the game uses in the OS, on Windows and without BetterF3
- `debugNativeImage` in the config tracks the images that are never closed, and `/atl clear_native_images` frees them and logs where they were created

### Changed
- The explicit garbage collection also gives unused memory back to Windows

## 2.1.0

### Added
- `/atl upload_report` uploads an earlier report of `/atl find_leaks` again

### Changed
- `/atl find_leaks` gives a link to share its report, which is easier to read and shows the mod of each suspect. It asks to confirm when the freeze could disconnect players
- `/atl find_leaks` compares the biggest classes with the check before it in the same session
- `/atl force_refresh` suggests `/atl find_leaks` when something leaked

### Fixed
- Memory leaks of BetterEnd, Cerulean, CFM Refurbished: Watt About Power?, Custom NPCs, DeceasedCraftSharp, Diegesis, Emberlens with Flywheel, FancyMenu, Immersive Engineering, JEI, L_Ender's Cataclysm, The Lost Cities, Moog's Glow Up, Mowzie's Mobs, Nameless Trinkets, Physics Mod, Quark, Slot Machine, Steam 'n' Rails, Structurify, Tree Harvester, Undead Revamped and VanillaBackport
- Stopped servers held by Forgified Fabric API through the fake players of other mods
- The warning about a skipped fix with Entity Model Features 3.3.4 and newer, which doesn't need it

## 2.0.0

### Added
- `/atl find_leaks` takes a heap dump and reports what is holding the leaked objects
- `/atl prune_dumps` deletes the heap dumps that `/atl find_leaks` kept
- `heapDumpDirectory` in the config puts the heap dumps in another folder

### Fixed
- Memory leaks of Applied E, Ars Nouveau, Citadel, CoFH Core, Crafting Tweaks, Create, Draconic Evolution, ElementalCraft, EMI Loot, Forgified Fabric API, Immersive Vehicles (MTS), LibX, NEI Features for JEI, Patchouli, Project Red Expansion, Sophisticated Core, UtilitiX and XaeroLib
- Old client levels held by the Forge event bus
- Existing fixes now support newer versions of ClientSort, Difficulty Lock, EMI Loot, Fire Spread Tweaks and GeckoLib
