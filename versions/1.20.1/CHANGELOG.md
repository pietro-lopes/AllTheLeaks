# Changelog of 1.20.1

Write changes under `[Unreleased]`. The publish workflow raises `modVersion` and renames that section to the new version.

## [Unreleased]

### Changed
- The report of `/atl find_leaks` tells more about what a `ThreadLocal` holds: the thread, the field that keeps the `ThreadLocal`, and the mod that makes its values

### Fixed
- Players and other entities held by the last hit that the Extendo Grip of Create remembers, before only a respawn was covered ([Create #10070](https://github.com/Creators-of-Create/Create/issues/10070))
- Memory leaks of Elytra Trims, Mutant Monsters and Puzzles Lib

## 2.3.0

### Added
- A screen to search for leaks without commands: the Config button of All The Leaks in the mod list opens it, also from the main menu. It checks for leaks, runs `/atl find_leaks` with checkboxes for its options, opens or copies the last report, and changes the settings. Toasts tell when something is done
- `mainMenuButton` in the config adds a button for that screen to the main menu. It is off by default
- `disableAllFixes` in the config turns off every leak fix, to compare the game with and without them. The report of `/atl find_leaks` says so
- `clearJeiPluginFields` in the config clears what the plugins of other mods keep of JEI when it stops, for example after leaving a world, and the recipe categories that JEI keeps itself. It is off by default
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
- Client chunks and block entities left behind by a teleport or a lower render distance, held by Minecraft, Forge and mods that wait for the chunk unload event ([NeoForge #3902](https://github.com/neoforged/NeoForge/issues/3902))
- Unloaded chunks held by the removed block entity tickers of dimensions that stopped ticking. Before, they were only released when checking for leaks
- Old client levels and entities held by the animation variables of GeckoLib, also when another mod sets them. Only their numbers are kept after each frame
- Old client levels and entities held by Fauna Engine, which Book of Dragons uses: the last rendered entity, the arrow shown in dragons and the particle batches
- Old players held by the generated textures of Palladium, and by its power screen, which scripts of addons such as Alien Evolution keep after it is closed
- Entities and levels held by the entity maps of Cardinal-Lib
- Players that died or left, held by the functions of data packs and advancements that they ran. This is a bug of Minecraft, one of them could show up as more than a hundred suspects
- Players that died or left, held by Apoli, which Origins uses
- Old levels held by Areas after it looked for signs in them
- Players that died or left, held by Sanity: Descent Into Madness
- Old levels held by the poisson disc providers of Dynamic Trees, which it adds again while the world is saved
- Old levels held by the last Myrmex hive that Ice and Fire generated
- Old levels held by the bow effects of Simply Bows, and by the bee that it renders on arrows
- Old entities and block entities held by GeckoLib, which only registers items now. Bosses'Rise registered every boss and door
- Closed screens held by Immersive Screens, with the players and levels they belong to
- Old players held by the last clicked slot in Sounds
- Old entities held by the pending and cached steps of Presence Footsteps
- Old client levels held by the waypoints that Xaero's World Map looked at last
- Old entities held by the models that Musket Mod changes
- Players that died, held by Corpse when another mod cancels their drops
- Players that died, held by the Curios layer of Accessories
- Old players held by the spell wheel of Iron's Spells 'n Spellbooks
- Old players and levels held by Tree Harvester until the next tree is cut
- Old levels held by The Lost Cities until the next city is generated
- Old client levels held by the cables, pipes and transporters of Mekanism after changing the dimension
- Old players and client levels held by the staff and bow renderers of Draconic Evolution
- Old players and client levels held by Jade while the player looks at nothing
- Old client players held by the dodge animations of Elenai Dodge 2
- Players that left, held by Dynamic Lights and by Radiant Gear when it is used with it
- Old players held by the structure screens of Prefab
- Old client players held by Crawl on Demand
- Old client levels and block entities held by the chunk update tasks of Enhanced Block Entities
- Item stacks held by the tooltip cache of Legendary Tooltips, and through Apoli the old players with them
- Old levels held by Ecliptic Seasons when something asks for the season while the world closes
- Old client players held by the quests of Questlog after a respawn or a change of dimension
- Old client levels held by the example entities of Hex Casting recipes
- Old client levels held by the particle list of Smart Particles
- Players that died, held by the rarity data of Iron's Restrictions
- Players that died, held by Bandwidth Optimizer
- Old client players held by the item that Punchy drew last
- Old client levels held by the coast of Island Wave
- Old client levels and entities held by the effects of Immersive Particles after changing the dimension
- Old entities and client levels held by Roundabout after rendering the items that they hold
- Old client levels held by the entity models of Blueprint, which Upgrade Aquatic uses
- Unloaded chunks held by the paths of mobs that use Citadel, such as the leafcutter ants of Alex's Mobs
- Old client levels held by the light of Profet's Blocklook, which Profet's Veinminer contains, in dimensions without a sky
- Old entities held by Munch after another mod cancels the rendering of an item
- Mobs of Dawn of the Flood that were never released after they died or were unloaded, and those rendered last
- Unloaded levels held by Voxy Server Side
- Old entities and client levels held by the elytra renderer when Origins (Apoli) is installed
- Players held by armor that is rendered with GeckoLib, such as TROL Armor with Origins
- Unloaded chunks held by the paths of Ice and Fire mobs
- The player who runs `/atl find_leaks` is no longer held until the search ends
- Unloaded levels and chunks held by the leaves cache of Dynamic Trees: Tweaks in the threads that generate chunks
- Old entities held by the GeckoLib render layers of Palladium
- Players that died or left, held by their items in a corpse or a chest when Origins (Apoli) or Apugli is installed
- Unloaded chunks held by the last path of an NPC of Custom NPCs
- Old players held by the 1.0.0 port of Presence Footsteps
- Old players held by Voxy World Gen V2 after they respawn
- Old levels held by Ecliptic Seasons: Voxy Compact when the renderer of Voxy failed to start
- The report of `/atl find_leaks` showed `PLEASE_CHANGE_ME` as the modpack when the pack did not set its name in Better Compatibility Checker
- Old players held by the anvil and grindstone recipes of JEI after leaving a world. JEI 15.75.0.236 and newer clear them on their own

## 2.2.0

### Added
- The debug screen shows the memory that the game uses in the OS, on Windows and without BetterF3
- `debugNativeImage` in the config tracks the images that are never closed, and `/atl clear_native_images` frees them and logs where they were created
- `/atl process_dump` makes the report of a heap dump that has none, for example when the game was closed before `/atl find_leaks` was done. It takes the path of any `.hprof` file. After `/atl dominators` it makes a report that has both the leaks and the dominators of the same heap dump
- `/atl dominators` shows what uses the memory of a heap dump, leaked or not: the biggest objects, and how much each mod and class keeps in memory. The next one in the same session compares with it, and `/atl find_leaks` adds the last one to its report. It also shows how much the leaked objects in that heap dump keep. It also works without the game: `java -Xmx6g -jar heapleaks-<version>.jar dominators <dump>`, with the jar from `META-INF/jarjar`
- `/atl find_leaks dominators` finds the leaks and what uses the memory with one heap dump, and puts both into one report. It works with `force` and `delete_dump` too
- `/atl find_leaks force` takes the heap dump and makes the report also when nothing leaked

### Changed
- The messages in chat can be translated, and there is a Brazilian Portuguese translation. Files are shown relative to the game folder
- The explicit garbage collection also gives unused memory back to Windows
- `/atl find_leaks` blames fewer and more exact references, looks for what holds servers first, then players, levels and chunks. It shows why an entity was removed, and blames what still holds it instead of the entity
- `/atl find_leaks` shows how much memory the leaked objects keep, in total and for each leaked class. Nothing is counted twice
- The report of `/atl find_leaks` lists the events that happened before the heap dump, such as world joins, player clones and server stops
- The report of `/atl find_leaks` has its class histogram in a group of its own, at the end
- The report of `/atl find_leaks` shows the name and version of the modpack, when it has Better Compatibility Checker

### Fixed
- Fake levels held by the dummy connection of Forge's fake players when another mod replaces how their advancements are stored
- Memory leaks of Arknights Endfield, BlockUI, Botania, CodeChicken Lib, EMI, LDLib, MineColonies, NEI Features for JEI and Touhou Little Maid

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
