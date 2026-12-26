# Changelog of 1.20.1

The workflow publishes the section that matches `modVersion`, without the part after the `+`.

## 2.0.0

### Added
- `/atl find_leaks` takes a heap dump and reports what is holding the leaked objects
- `/atl prune_dumps` deletes the heap dumps that `/atl find_leaks` kept
- `heapDumpDirectory` in the config puts the heap dumps in another folder

### Fixed
- Memory leaks of Applied E, Ars Nouveau, Citadel, CoFH Core, Crafting Tweaks, Create, Draconic Evolution, ElementalCraft, EMI Loot, Forgified Fabric API, Immersive Vehicles (MTS), LibX, NEI Features for JEI, Patchouli, Project Red Expansion, Sophisticated Core, UtilitiX and XaeroLib
- Old client levels held by the Forge event bus
- Existing fixes now support newer versions of ClientSort, Difficulty Lock, EMI Loot, Fire Spread Tweaks and GeckoLib
