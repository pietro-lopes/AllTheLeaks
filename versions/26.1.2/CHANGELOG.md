# Changelog of 26.1.2

Write changes under `[Unreleased]`, in words that players understand. List the mods of leak fixes as bullet points. The
publish workflow raises `mod_version` and renames that section to the new version.

## [Unreleased]

### Changed
- Leak reports give mod authors more details about some leaks that were hard to trace before
- Leak reports show the full name of a mod the first time it comes up, not only its id

### Fixed
- After playing singleplayer and then joining a multiplayer server, the whole singleplayer world could stay in memory

### Memory leaks fixed
Old worlds, chunks, players or mobs could stay in memory because of these mods, so the game used more of it than it needs:

- Chunky
- Discord Chat Mod
- Item Interactions
- Neruina
- ReplicateFantasy
- Simple Voice Chat
- Starcatcher
- Xaero's Minimap
- Xaero's World Map

## 1.2.0

### Added
- A screen to search for leaks without typing commands. Open it with the Config button of All The Leaks in the mod list, also from the main menu. There you can check for leaks, make a report, open or copy the last one and change the settings
- A button for that screen in the main menu, if you turn on `mainMenuButton` in the config
- `disableAllFixes` in the config turns off every leak fix, so you can compare the game with and without them
- `clearJeiPluginFields` in the config frees more of the memory that JEI and its addons keep after you leave a world. It is off by default. It also turns on the fix for Inventory Tweaks
- `/atl force_refresh` and `/atl find_leaks` find more kinds of leaks: what is left after `/reload`, old connections, and what is left of JEI
- A warning in the log when a mod makes the game load its resources twice while it starts, which makes the start slower

### Changed
- Reports blame the right mod more often, also for leaks that have to do with JEI
- Memory that a mod frees by itself after a while is no longer shown as a leak. This clears the network statistics of Connectivity each time you check for leaks
- When a report can't be uploaded, the message links to the website, where you can upload the file by hand
- The names in the list of leaks are easier to understand

### Fixed
- Leaks of chunks that stay behind after a teleport or a lower render distance are found now, they were never shown before
- Running `/atl find_leaks` no longer keeps the player in memory until the search ends

### Memory leaks fixed
Old worlds, chunks, players or mobs could stay in memory because of these mods, so the game used more of it than it needs:

- Ender IO
- Immersive Engineering
- Minecraft and NeoForge ([NeoForge #3902](https://github.com/neoforged/NeoForge/issues/3902))
- Nature's Aura

## 1.1.0

### Added
- The mod has an icon in the mod list
- `/atl dominators` shows what uses your memory, leaked or not: the biggest things in it, and how much each mod uses. Run it again to compare
- `/atl find_leaks dominators` searches for leaks and shows what uses your memory, in one report
- `/atl find_leaks force` makes a report even when nothing leaked
- `/atl process_dump` makes the report later, for example when you closed the game before `/atl find_leaks` was done
- For mod authors: memory can also be analysed without the game, with `java -Xmx6g -jar heapleaks-<version>.jar dominators <dump>`. The jar is in `META-INF/jarjar`

### Changed
- Reports are shorter and blame the right mod more often
- Reports show how much memory the leaks use
- Reports show what happened before, such as joining a world or respawning
- Reports show the name and version of the modpack, if it has Better Compatibility Checker
- The chat messages can be translated, and there is a Brazilian Portuguese translation

### Memory leaks fixed
Old worlds, chunks, players or mobs could stay in memory because of these mods, so the game used more of it than it needs:

- Easy Villagers, together with Entity Texture Features
- EvilCraft (Cyclops Core)

## 1.0.0

First release for 26.1.2.

### Added
- `/atl find_leaks` searches for what causes the leaks and makes a report with a link to share. It asks first when the freeze could disconnect players
- `/atl upload_report` uploads an earlier report again
- `/atl prune_dumps` deletes the big memory files that `/atl find_leaks` kept
- `skipMods` in the config skips the fixes for the mods you list, for example `"skipMods": ["jade"]`

### Memory leaks fixed
Old worlds, chunks, players or mobs could stay in memory because of these mods. Most were found in the modpacks FTB Evolution 2 and All the Mods 11:

- Bad Packets
- Collective
- DimStorage
- Easy NPC
- Easy Villagers
- Fusion
- Ice and Fire Community Edition
- Jade
- JAWR: Forbidden Magic
- Jonn's Trophies
- KubeJS
- Logistics Networks
- Minecraft and NeoForge
- Mutant Monsters
- NeoSync
- Nodeworks
- Oritech
- Patchouli
- Reliquary Reincarnations
- Serene Seasons
- SG Economy API
- Sophisticated Inventory Interactions
- Structurify
- The Bumblezone
- Witchery
