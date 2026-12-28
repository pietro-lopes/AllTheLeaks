# Changelog of 1.21.1

Write changes under `[Unreleased]`. The publish workflow raises `modVersion` and renames that section to the new version.

## [Unreleased]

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
