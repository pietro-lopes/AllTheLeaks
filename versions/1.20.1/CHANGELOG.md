# Changelog of 1.20.1

Write changes under `[Unreleased]`, in words that players understand. List the mods of leak fixes as bullet points. The
publish workflow raises `modVersion` and renames that section to the new version.

## [Unreleased]

### Changed
- Leak reports give mod authors more details about some leaks that were hard to trace before
- Leak reports show the full name of a mod the first time it comes up, not only its id

### Fixed
- After playing singleplayer and then joining a multiplayer server, the whole singleplayer world could stay in memory

### Memory leaks fixed
Old worlds, chunks, players or mobs could stay in memory because of these mods, so the game used more of it than it needs:

- Archery Expansion
- BCLib: Before Dawn
- Bobby Reforged, which kept two copies of every chunk it saved
- Chunky
- Citadel, animals in books such as the Animal Dictionary
- Cold Sweat
- Copycats+
- CraftTweaker
- Create, when using a schematic
- Create, when using the Extendo Grip ([Create #10070](https://github.com/Creators-of-Create/Create/issues/10070))
- CustomNPCs
- Diegesis, after a respawn
- Discord Chat Mod
- Easy Mob Farm
- Elytra Trims
- Epic Fight
- Fluffy Fur
- Forestry: Community Edition
- Hexal, after a respawn
- Immersive Melodies
- Immersive Paintings
- ImmersiveMC
- Industrial Cigarette Factory
- JEI 15.35 to 15.58, after changing dimension or respawning
- JEI 15.57 and newer, after previewing a bookmarked recipe
- KubeJS
- Lightman's Currency
- Lithostitched
- MineColonies, when its citizens looked for a path
- Minecraft Comes Alive Reborn
- Mutant Monsters
- Mystical Agriculture, when wearing armor with augments
- Neo ECO AE Extension, after looking at its multiblocks in JEI
- Neruina
- NukaTeam's Gun Lib
- Pickable Pets
- PneumaticCraft: Repressurized, after other players were near you
- Puzzles Lib
- Questlog
- Reliable EMI
- ReplicateFantasy
- Simple Voice Chat
- Simply Jetpacks 2, after a respawn
- Skeleton Horse Spawn
- Sophisticated Storage in Motion
- Spice of Life: Berry Edition
- Star Worm Economy
- Starcatcher
- Structurify
- Townstead
- Unium
- Unlit Campfire
- Woot Revived
- Xaero's Minimap
- Zombie Horse Spawn

## 2.3.0

### Added
- A screen to search for leaks without typing commands. Open it with the Config button of All The Leaks in the mod list, also from the main menu. There you can check for leaks, make a report, open or copy the last one and change the settings
- A button for that screen in the main menu, if you turn on `mainMenuButton` in the config
- `disableAllFixes` in the config turns off every leak fix, so you can compare the game with and without them
- `clearJeiPluginFields` in the config frees more of the memory that JEI and its addons keep after you leave a world. It is off by default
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
- Reports showed `PLEASE_CHANGE_ME` as the modpack when the pack did not set its name in Better Compatibility Checker

### Memory leaks fixed
Old worlds, chunks, players or mobs could stay in memory because of these mods, so the game used more of it than it needs:

- Accessories
- Alex's Mobs (Citadel)
- Apoli (used by Origins)
- Apugli
- Areas
- Bandwidth Optimizer
- Blueprint (used by Upgrade Aquatic)
- Bosses'Rise
- Cardinal-Lib
- Corpse
- Crawl on Demand
- Custom NPCs
- Dawn of the Flood
- Draconic Evolution
- Dynamic Lights
- Dynamic Trees
- Dynamic Trees: Tweaks
- Ecliptic Seasons
- Ecliptic Seasons: Voxy Compact
- Elenai Dodge 2
- Enhanced Block Entities
- Fauna Engine (used by Book of Dragons)
- GeckoLib
- Hex Casting
- Ice and Fire
- Immersive Particles
- Immersive Screens
- Iron's Restrictions
- Iron's Spells 'n Spellbooks
- Island Wave
- Jade
- JEI before 15.75.0.236
- Legendary Tooltips
- Mekanism
- Minecraft and Forge ([NeoForge #3902](https://github.com/neoforged/NeoForge/issues/3902))
- Munch
- Musket Mod
- Palladium, also with addons such as Alien Evolution
- Prefab
- Presence Footsteps, also the 1.0.0 port
- Profet's Blocklook (used by Profet's Veinminer)
- Punchy
- Questlog
- Radiant Gear
- Roundabout
- Sanity: Descent Into Madness
- Simply Bows
- Smart Particles
- Sounds
- The Lost Cities
- Tree Harvester
- TROL Armor
- Voxy Server Side
- Voxy World Gen V2
- Xaero's World Map

## 2.2.0

### Added
- The debug screen (F3) shows how much memory the game really uses, on Windows and without BetterF3
- `debugNativeImage` in the config finds images that are never freed, and `/atl clear_native_images` frees them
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
- Cleaning up memory also gives unused memory back to Windows

### Memory leaks fixed
Old worlds, chunks, players or mobs could stay in memory because of these mods, so the game used more of it than it needs:

- Arknights Endfield
- BlockUI
- Botania
- CodeChicken Lib
- EMI
- Forge
- LDLib
- MineColonies
- NEI Features for JEI
- Touhou Little Maid

## 2.1.0

### Added
- `/atl upload_report` uploads an earlier report of `/atl find_leaks` again

### Changed
- `/atl find_leaks` gives a link to share its report, which is easier to read and shows the mod behind each leak. It asks first when the freeze could disconnect players
- `/atl find_leaks` compares what uses the most memory with the check before it
- `/atl force_refresh` suggests `/atl find_leaks` when something leaked

### Fixed
- The warning about a skipped fix with Entity Model Features 3.3.4 and newer, which doesn't need it

### Memory leaks fixed
Old worlds, chunks, players or mobs could stay in memory because of these mods, so the game used more of it than it needs:

- BetterEnd
- Cerulean
- CFM Refurbished: Watt About Power?
- Custom NPCs
- DeceasedCraftSharp
- Diegesis
- Emberlens with Flywheel
- FancyMenu
- Forgified Fabric API
- Immersive Engineering
- JEI
- L_Ender's Cataclysm
- Moog's Glow Up
- Mowzie's Mobs
- Nameless Trinkets
- Physics Mod
- Quark
- Slot Machine
- Steam 'n' Rails
- Structurify
- The Lost Cities
- Tree Harvester
- Undead Revamped
- VanillaBackport

## 2.0.0

### Added
- `/atl find_leaks` searches for what causes the leaks and makes a report
- `/atl prune_dumps` deletes the big memory files that `/atl find_leaks` kept
- `heapDumpDirectory` in the config puts those files in another folder

### Fixed
- The older fixes also work with newer versions of ClientSort, Difficulty Lock, EMI Loot, Fire Spread Tweaks and GeckoLib

### Memory leaks fixed
Old worlds, chunks, players or mobs could stay in memory because of these mods, so the game used more of it than it needs:

- Applied E
- Ars Nouveau
- Citadel
- CoFH Core
- Crafting Tweaks
- Create
- Draconic Evolution
- ElementalCraft
- EMI Loot
- Forge
- Forgified Fabric API
- Immersive Vehicles (MTS)
- LibX
- NEI Features for JEI
- Patchouli
- Project Red Expansion
- Sophisticated Core
- UtilitiX
- XaeroLib
