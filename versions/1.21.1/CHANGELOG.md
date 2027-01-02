# Changelog of 1.21.1

Write changes under `[Unreleased]`, in words that players understand. List the mods of leak fixes as bullet points. The
publish workflow raises `modVersion` and renames that section to the new version.

## [Unreleased]

### Changed
- Leak reports give mod authors more details about some leaks that were hard to trace before
- Leak reports show the full name of a mod the first time it comes up, not only its id

### Fixed
- Errors with the ore hammers of AllTheOres, which could break a part of JEI ([#118](https://github.com/pietro-lopes/AllTheLeaks/issues/118))
- After playing singleplayer and then joining a multiplayer server, the whole singleplayer world could stay in memory

### Memory leaks fixed
Old worlds, chunks, players or mobs could stay in memory because of these mods, so the game used more of it than it needs:

- Adaptive Performance Tweaks, together with Supplementaries
- Alex's Caves, when rendering its mobs
- Alex's Mobs (Citadel), when its mobs looked for a path
- Amber, after dying
- Antarchy, with the looping sounds of its mobs
- AntOS Computer, when using a computer
- AzureLib, when rendering its animated mobs
- Bobby ReNeoForged, which kept two copies of every chunk it saved
- Chunky
- Citadel, animals in books such as the Animal Dictionary
- Cobblemon, after a respawn or when a player leaves
- Cold Sweat, after dying
- Connectible Chains 2.5 and 2.6
- Copycats+
- CraftTweaker
- Create, when using a schematic
- Create, when using the Extendo Grip ([Create #10070](https://github.com/Creators-of-Create/Create/issues/10070))
- Create: Step Up, after looking at one of its Ponder scenes
- Create: TFMG Community Edition, after looking at one of its Ponder scenes
- CustomNPCs
- Discord Chat Mod
- Easy Mob Farm
- EMF Compat Core
- Epic Fight, before 21.18.0
- Evil Crawling Thing, after dying
- Fairy Lights
- Forestry: Community Edition
- Gadgets & Gizmos
- Ice and Fire Community Edition (Uranus), when its mobs looked for a path
- ImmersiveMC
- Industrial Cigarette Factory
- Item Interactions
- Knight Lib
- Konfig, after dying
- Lightman's Currency
- LivelierPokemon
- Minecraft Comes Alive Reborn
- MineColonies, when its citizens looked for a path
- Mutant Monsters, when rendering the Mutant Skeleton
- Mystical Agriculture, when wearing armor with augments
- Neruina
- NukaTeam's Gun Lib
- Olympus!
- ParCool X Sable, after dying
- Power Grid, after dying
- Project Red - Expansion
- Radical Cobblemon Trainers
- Reliable EMI
- ReplicateFantasy
- ShieldGrid, together with Sable
- Simple Voice Chat
- Simply Jetpacks 2, after a respawn
- Skeleton Horse Spawn
- Sophisticated Storage in Motion
- Spice of Life: Berry Edition
- Star Worm Economy
- Starcatcher
- Structurify
- Superhero Mod (Thematic Core), after dying
- Synaxis, together with Supplementaries
- TaCZ Mechanics, which kept every sound that was played
- Townstead
- Unium
- Unlit Campfire
- Viltrumite Flight, after dying while flying
- Woot Revived
- Xaero's Minimap
- Xaero's World Map
- Zombie Horse Spawn

## 2.2.0

### Fixed
- The JEI recipes of MineColonies no longer disappear after you leave a world and join again. This was caused by All The Leaks
- Leaks of chunks that stay behind after a teleport or a lower render distance are found now, they were never shown before
- Running `/atl find_leaks` no longer keeps the player in memory until the search ends
- The fixes for Iron's Spells 'n Spellbooks are no longer used with 4.0.0 and newer, where they no longer fit

### Memory leaks fixed
Old worlds, chunks, players or mobs could stay in memory because of these mods, so the game used more of it than it needs:

- Adaptive Nemesis
- Applied Construction Sticks ([#4](https://github.com/benbenlaw/Applied-Construction-Sticks/issues/4))
- Ars Affinity 1.0.3 and newer ([#40](https://github.com/zeroregard/Ars-Affinity/issues/40))
- BetterF3
- Bosses of Mass Destruction
- Celestisynth
- Cold Sweat
- Create 6.0.10 ([#9858](https://github.com/Creators-of-Create/Create/issues/9858))
- Create: Aeronautics, Simulated and Sable
- Create: Connected
- Create: Pocket Sized
- Dashpanels
- Deep Seas
- Dimension Stacking
- Diorama
- Ender IO
- Fauna Engine (used by Book of Dragons)
- Gadgets & Gizmos
- GeckoLib
- Hephaestus Tools ([#35](https://github.com/titammods/hephaestustools/issues/35))
- Immersive Engineering
- Immersive Vehicles
- Iron's Spells 'n Spellbooks ([#1325](https://github.com/iron431/irons-spells-n-spellbooks/issues/1325))
- Jade
- Jade Addons
- JEI
- Juicy Chests
- Knight Lib
- Lithium ([#783](https://github.com/CaffeineMC/lithium/issues/783))
- Loconautics
- Minecraft and NeoForge ([NeoForge #3902](https://github.com/neoforged/NeoForge/issues/3902))
- Naturalist
- Nature's Aura
- Olympus!
- Oritech ([#895](https://github.com/Rearth/Oritech/issues/895))
- Pollution of the Realms
- Presence Footsteps
- Pym
- Radical Cobblemon Trainers
- Reactive
- Sodium ([#4081](https://github.com/CaffeineMC/sodium/issues/4081))
- Sophisticated Core, when wearing a backpack with Accessories
- The Awakening
- Tidy Pockets
- Vaskar's Remains
- Waves 1.6
- Xaero's Minimap
- Xaero's World Map

### Added
- A screen to search for leaks without typing commands. Open it with the Config button of All The Leaks in the mod list, also from the main menu. There you can check for leaks, make a report, open or copy the last one and change the settings
- A button for that screen in the main menu, if you turn on `mainMenuButton` in the config
- `disableAllFixes` in the config turns off every leak fix, so you can compare the game with and without them
- `clearJeiPluginFields` in the config frees more of the memory that JEI and its addons keep after you leave a world. It is off by default. It also turns on the fixes for Inventory Tweaks, Loconautics and Zeta (Quark)
- `/atl force_refresh` and `/atl find_leaks` find more kinds of leaks: what is left after `/reload`, old connections, and what is left of JEI
- A warning in the log when a mod makes the game load its resources twice while it starts, which makes the start slower

### Changed
- Reports blame the right mod more often, also for leaks that have to do with JEI
- Memory that a mod frees by itself after a while is no longer shown as a leak. This clears the network statistics of Connectivity each time you check for leaks
- When a report can't be uploaded, the message links to the website, where you can upload the file by hand
- The names in the list of leaks are easier to understand

## 2.1.0

### Added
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

- Alex's Mobs (Citadel)
- Aquamirae
- Cobblemon
- Lithium
- Modonomicon
- Nature's Aura

## 2.0.0

### Added
- `/atl find_leaks` searches for what causes the leaks and makes a report with a link to share. It asks first when the freeze could disconnect players
- `/atl upload_report` uploads an earlier report again
- `/atl prune_dumps` deletes the big memory files that `/atl find_leaks` kept
- `heapDumpDirectory` in the config puts those files in another folder
- `skipMods` in the config skips the fixes for the mods you list, for example `"skipMods": ["create"]`
- `verbose` in the config shows more details in the list of leaks

### Memory leaks fixed
Old worlds, chunks, players or mobs could stay in memory because of these mods, so the game used more of it than it needs:

- Aaron
- Actually Additions
- Aquamirae
- Ars Nouveau
- Biolith
- BlockUI
- Blueprint
- Bosses of Mass Destruction
- Cataclysm
- Charta
- Cobblemon
- Cult of Azazel
- Draconic Evolution
- Dragon Mounts Remastered
- EMI Loot
- Flywheel
- GeOre Nouveau
- Ice and Fire
- Logistics Networks
- Minecraft
- Modonomicon
- Mowzie's Mobs
- Oritech
- PKG Badges
- Quark
- Radical Cobblemon Trainers
- Spectrum
- TFMG
- The Bumblezone
- Tropicraft
- Upgrade Aquatic
- Vampirism
- Vanilla Backport
- Weaver's Paradise
