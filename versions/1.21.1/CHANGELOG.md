# Changelog of 1.21.1

Write changes under `[Unreleased]`. The publish workflow raises `modVersion` and renames that section to the new version.

## [Unreleased]

### Added
- `/atl process_dump` makes the report of a heap dump that has none, for example when the game was closed before `/atl find_leaks` was done. It takes the path of any `.hprof` file

### Changed
- `/atl find_leaks` blames fewer and more exact references, looks for what holds servers first, then players, levels and chunks, and shows why an entity was removed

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
