import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

plugins {
    id("dev.kikugie.stonecutter")
    java
    idea
    `maven-publish`
    id("net.neoforged.moddev")
    id("com.diffplug.spotless") version "8.12.0"
}

val minecraftVersion = property("minecraftVersion") as String
val minecraftVersionRange = property("minecraftVersionRange") as String
val neoVersion = property("neoVersion") as String
val neoVersionRange = property("neoVersionRange") as String
val loaderVersionRange = property("loaderVersionRange") as String
val parchmentMcVersion = property("parchmentMcVersion") as String
val parchmentVersion = property("parchmentVersion") as String
val modId = property("modId") as String
val modName = property("modName") as String
val modLicense = property("modLicense") as String
val modVersion = property("modVersion") as String
val modGroupId = property("modGroupId") as String
val modAuthors = property("modAuthors") as String
val modDescription = property("modDescription") as String
val issVersionRange = property("issVersionRange") as String
val railcraftVersionRange = property("railcraftVersionRange") as String
val geckolibVersionRange = property("geckolibVersionRange") as String
val entityCullingVersionRange = property("entityCullingVersionRange") as String
val dummmmmmyVersionRange = property("dummmmmmyVersionRange") as String
val pneumaticcraftVersionRange = property("pneumaticcraftVersionRange") as String
val ambientsoundsVersionRange = property("ambientsoundsVersionRange") as String
val occultismVersionRange = property("occultismVersionRange") as String

repositories {
    mavenLocal()
    exclusiveContent {
        forRepository {
            maven("https://cursemaven.com")
        }
        filter {
            includeGroup("curse.maven")
        }
    }
    exclusiveContent {
        forRepository {
            maven("https://api.modrinth.com/maven")
        }
        filter {
            includeGroup("maven.modrinth")
        }
    }
    maven("https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/") {
        name = "GeckoLib"
        content {
            includeGroup("software.bernie.geckolib")
        }
    }
    maven {
        // saps.dev Maven (KubeJS and Rhino)
        url = uri("https://maven.latvian.dev/releases")
        content {
            includeGroup("dev.latvian.mods")
            includeGroup("dev.latvian.apps")
        }
    }
    maven {
        url = uri("https://jitpack.io")
        content {
            includeGroup("com.github.rtyley")
        }
    }

    maven {
        name = "Iron's Maven - Release"
        url = uri("https://code.redspace.io/releases")
    }

    maven("https://maven.bawnorton.com/releases") {
        content {
            includeGroup("com.github.bawnorton.mixinsquared")
        }
    }

    maven {
        // location of the maven that hosts JEI files since January 2023
        name = "Jared's maven"
        url = uri("https://maven.blamejared.com/")
    }
    maven {
        // location of a maven mirror for JEI files, as a fallback
        name = "ModMaven"
        url = uri("https://modmaven.dev")
    }

    // Only from the folder, or a server that is down fails the build
    exclusiveContent {
        forRepository {
            flatDir {
                dir("libs")
            }
        }
        filter {
            includeGroup("blank")
        }
    }
}
// credits to https://github.com/AppliedEnergistics/Applied-Energistics-2/blob/240d08f81c4ffd49a46ba9c0b505fbd22c1bed42/build.gradle#L305
spotless {
    java {
        target("src/*/java/dev/uncandango/alltheleaks/**/*.java")

        removeUnusedImports()
        endWithNewline()
        leadingTabsToSpaces()
        toggleOffOn()
        eclipse("4.29").configFile(rootProject.file("codeformat/codeformat.xml"))
        forbidWildcardImports()
    }
}

base {
    archivesName = modId
    group = modGroupId
    version = modVersion
}

apply(from = rootProject.file("gradle/open-issues.gradle.kts"))
apply(from = rootProject.file("gradle/integrity-checks.gradle.kts"))
apply(from = rootProject.file("gradle/fixes.gradle.kts"))
apply(from = rootProject.file("gradle/mod-list.gradle.kts"))
@Suppress("UNCHECKED_CAST")
val compileMods = extra["compileMods"] as List<String>

java.toolchain.languageVersion = JavaLanguageVersion.of(21)

sourceSets.named("main") {
    // Relative to this version, so Stonecutter adds src/neoforge/java of the root project and processes it
    java.srcDir("src/neoforge/java")
}

sourceSets {
    main {
        resources.srcDir("src/generated/resources")
    }
    create("jei") {
        compileClasspath += sourceSets.main.get().compileClasspath
        runtimeClasspath += sourceSets.main.get().runtimeClasspath
    }
    create("emi") {
        compileClasspath += sourceSets.main.get().compileClasspath
        runtimeClasspath += sourceSets.main.get().runtimeClasspath
    }
    create("jeiServer") {
        compileClasspath += sourceSets.main.get().compileClasspath
        runtimeClasspath += sourceSets.main.get().runtimeClasspath
    }
    create("emiServer") {
        compileClasspath += sourceSets.main.get().compileClasspath
        runtimeClasspath += sourceSets.main.get().runtimeClasspath
    }
}

// A separate dev-only mod that plays through a test world for /atl find_leaks, see src/leaktest/README.md.
// It is not part of the released jar. Build it with :1.21.1:leaktestJar, or add -PleakTest to a client run
val leaktestSourceSet = sourceSets.create("leaktest") {
    // KubeJS adds interfaces to Minecraft classes, so its classes are needed too
    compileClasspath += sourceSets.main.get().output + sourceSets.main.get().compileClasspath
}
val leakTest = hasProperty("leakTest")

// Loads only these mods in the dev runs, for a quick test of a few: -PonlyMods=<slug>,<slug>. They come from instanceMods,
// lockedMods and namedMods, the mods that they need have to be listed too
val onlyMods = (findProperty("onlyMods") as String?)?.split(",")?.map { it.trim() }

neoForge {
    version = neoVersion
    addModdingDependenciesTo(leaktestSourceSet)
    runs {
        register("client-jei") {
            client()
            sourceSet = sourceSets.getByName("jei")
        }
        register("client2-jei") {
            client()
            sourceSet = sourceSets.getByName("jei")
            programArguments.addAll("--username", "Dev2")
        }
        register("client-emi") {
            client()
            sourceSet = sourceSets.getByName("emi")
        }
        register("server-jei") {
            server()
            gameDirectory = file(if (onlyMods == null) "runs/server" else "runs/server-few")
            sourceSet = sourceSets.getByName("jeiServer")
        }
        register("server-emi") {
            server()
            gameDirectory = file(if (onlyMods == null) "runs/server" else "runs/server-few")
            sourceSet = sourceSets.getByName("emiServer")
        }
        configureEach {
            logLevel = org.slf4j.event.Level.DEBUG
            // The leak test goes through all the mods, joining the world again is very slow with less.
            // Set another limit with -PmaxMemory=<MB>, to run a server and a client at the same time
            val maxMemory = findProperty("maxMemory") ?: if (leakTest && onlyMods == null) 10000 else 8000
            jvmArgument("-Xmx${maxMemory}m")
            jvmArgument("-XX:+IgnoreUnrecognizedVMOptions")
            jvmArgument("-XX:+AllowEnhancedClassRedefinition")
            jvmArgument("-XX:+DisableExplicitGC")
            if (type.get().startsWith("client")) {
                // The leak test needs a lot of memory, see also LightGraphics
                programArguments.addAll("--width", if (leakTest) "854" else "1920", "--height", if (leakTest) "480" else "1080")
                // A few mods can't open the worlds of the other runs, so those have their own folder
                gameDirectory = file(if (onlyMods == null) "runs/client" else "runs/client-few")
                systemProperty("alltheleaks.indev", "true")
                systemProperty("mixin.debug.export", "true")
                if (leakTest) {
                    // Off by default. Models are only loaded when they are needed, which saves a lot of memory
                    systemProperty("modernfix.config.mixin.perf.dynamic_resources", "true")
                }
                jvmArguments.addAll(
                    "-XX:+UnlockExperimentalVMOptions",
                    "-XX:+UseG1GC",
                    "-XX:G1NewSizePercent=20",
                    "-XX:G1ReservePercent=20",
                    "-XX:MaxGCPauseMillis=50",
                    "-XX:G1HeapRegionSize=32M"
                )
                jvmArgument("-Xlog:safepoint:file=safepoint.log::filecount=0")
            }
        }
    }
    mods {
        register(modId) {
            sourceSet(sourceSets.main.get())
        }
        if (leakTest) {
            register("atlleaktest") {
                sourceSet(leaktestSourceSet)
            }
        }
    }
    parchment {
        minecraftVersion = parchmentMcVersion
        mappingsVersion = parchmentVersion
    }
}

val jeiRuntimeOnly: Configuration = configurations.getByName("jeiRuntimeOnly")
val emiRuntimeOnly: Configuration = configurations.getByName("emiRuntimeOnly")
val jeiServerRuntimeOnly: Configuration = configurations.getByName("jeiServerRuntimeOnly")
val emiServerRuntimeOnly: Configuration = configurations.getByName("emiServerRuntimeOnly")

// Which mods the dev runs load, set with -PdevMods=<mode> or in gradle.properties:
//   minimal  - only this mod and the libraries it needs
//   instance - the mods of instanceMods and lockedMods, or the ones in onlyMods
val devMods = findProperty("devMods") as String? ?: "instance"
require(devMods in listOf("minimal", "instance")) { "Unknown devMods \"$devMods\", use minimal or instance" }

// Mods loaded in their newest file, alphas included, for this version of Minecraft, as "<slug>-<project id>".
// The ones that are commented out can't be loaded
val instanceMods = listOf(
    "aaron-1384284",
    // "accessories-938917",
    // "accessories-cc-layer-1005683", // has its own Curios
    // "accessories-compat-layer-1315611",
    "actually-additions-228404",
    "adaptive-performance-tweaks-450269",
    "adorned-1036809",
    "advancedae-1084104",
    "alexs-caves-unofficial-port-1420348",
    "alexs-mobs-1-21-1-port-1415721",
    "all-the-arcanist-gear-1094032",
    "all-the-tweaks-364120",
    "amber-lib-1139910",
    "ambientsounds-254284",
    "an-adaptive-nemesis-1530829",
    "another-config-manager-1719301",
    "antarchy-1504802",
    "anthology-1741821",
    "antos-1700593",
    "apotheosis-313970",
    "apothic-attributes-898963",
    "apothic-enchanting-1063926",
    "apothic-spawners-986583",
    "applied-construction-sticks-1452253",
    "applied-energistics-2-223794",
    "aquamirae-536254",
    "architectury-api-419699",
    "ars-affinity-1319260",
    "ars-elemancy-1153666",
    "ars-elemental-561470",
    "ars-hex-unity-1357380",
    "ars-nouveau-401955",
    "athena-841890",
    "azurelib-817423",
    "badpackets-615134",
    "balm-531761",
    "better-advanced-tooltips-1637623",
    "better-compatibility-checker-551894",
    "betterf3-401648",
    "biolith-852512",
    "blockui-522992",
    "blueprint-382216",
    "bobby-reneoforged-1538660",
    "book-of-dragons-1413424",
    "bosses-of-mass-destruction-forge-941573",
    "brandons-core-231382",
    "building-gadgets-298187",
    "cb-multipart-258426",
    "celestisynth-1-21-1-1672331",
    "cerbons-api-955605",
    "charta-1150549",
    "chunky-pregenerator-forge-485681",
    "citadel-1-21-1-port-1415723",
    "cloth-config-348521",
    "coastal-waves-1155936",
    "cobblemon-687131",
    "codechicken-lib-1-8-242818",
    "cold-sweat-506194",
    "collective-342584",
    "common-network-806044",
    "configurable-1092048",
    "connectivity-470193",
    "construction-sticks-1156098",
    "cooking-for-blockheads-231484",
    "copycats-968398",
    // "corail-tombstone-243707",
    "coroutil-237749",
    "crafting-tweaks-233071",
    "crafttweaker-239197",
    "crash-utilities-371813",
    "create-328085",
    "create-aeronautics-676721",
    "create-aeronautics-gadgets-and-gizmos-1537945",
    "create-connected-947914",
    "create-step-up-1787736",
    "createloconautics-1793084",
    "creativecore-257814",
    "cucumber-272335",
    "cult-of-azazel-1571005",
    "cupboard-326652",
    "curios-309927",
    "curios-continuation-1037991",
    "customnpcs-unofficial-1052708",
    "cyclops-core-232758",
    "dashpanels-1585610",
    "datapack-anvil-432817",
    "diorama-1748961",
    "discord-chat-connect-1198238",
    "dmr-975216",
    "doggy-talents-next-694492",
    "domum-ornamentum-527361",
    "draconic-evolution-223565",
    "easy-mob-farm-563464",
    "easy-villagers-400514",
    "elemental-craft-395158",
    "emi-580555",
    "emi-loot-681783",
    "emf-compat-core-1605113",
    "ender-io-64578",
    "ender-storage-1-8-245174",
    "entity-model-features-844662",
    "entity-texture-features-fabric-568563",
    "entityculling-448233",
    "eternal-starlight-1080592",
    "evil-crawling-thing-java-port-1837042",
    "evilcraft-74610",
    "ex-pattern-provider-892005",
    "extreme-reactors-250277",
    "fairylights-1537594",
    "fancy-tab-sections-1537163",
    "fastworkbench-288885",
    "fauna-engine-1766276",
    "ferritecore-429235",
    "findme-291936",
    "flux-networks-248020",
    "forestry-ce-butterflies-1659042",
    "forestry-community-edition-1056828",
    "forgeendertech-244844",
    "fragmentum-neoforge-1123977",
    "ftb-chunks-forge-314906",
    "ftb-jei-extras-1103259",
    "ftb-library-forge-404465",
    "ftb-quests-forge-289412",
    "ftb-teams-forge-404468",
    "fzzy-config-1005914",
    "geckolib-388172",
    "genetics-resequenced-1040563",
    "geore-530544",
    "geore-nouveau-667803",
    "glitchcore-955399",
    "glodium-957920",
    "guideme-1173950",
    "hephaestus-tools-1725286",
    "hexerei-548599",
    "iceandfire-ce-1040076",
    "iceberg-520110",
    "immersive-engineering-231951",
    "immersivemc-607017",
    "industrial-cigarette-factory-1784998",
    "industrial-foregoing-266515",
    "integrated-api-817709",
    "inventory-tweaks-refoxed-976858",
    "irons-lib-1492763",
    "irregular-implements-1340717",
    "iskanderts-library-1516512",
    "jade-324717",
    "jade-addons-583345",
    "jei-238222",
    "jonns-trophies-510170",
    "journeymap-32274",
    "juicy-chests-animated-chest-opening-loot-reveal-1812122",
    "jupiter-1072905",
    "just-dire-things-1002348",
    "just-enough-professions-jep-417645",
    "knight-lib-1105855",
    "konfig-1479633",
    "kotlin-for-forge-351264",
    "kubejs-238086",
    "ldlib-626676",
    "lendercataclysm-551586",
    "libtooltips-1370245",
    "lightmans-currency-472521",
    "lionfish-api-1001614",
    "livelierpokemon-1190921",
    "lodestone-616457",
    "logistics-network-1448257",
    "lootr-361276",
    "mahou-tsukai-342543",
    "malum-484064",
    "mekanism-268560",
    "mezzconfig-1689768",
    "mffs-238546",
    "minecolonies-245506",
    "minecraft-transport-simulator-286703",
    "mmmmmmmmmmmm-225738",
    "modernfix-790626",
    "modonomicon-538392",
    "modopedia-1132038",
    "mouse-tweaks-60089",
    "mowzies-mobs-250498",
    "multi-piston-303278",
    "mutant-monsters-852665",
    "mystical-agriculture-246640",
    "naturalist-627986",
    "natures-aura-306626",
    "nautec-1107394",
    "neruina-851046",
    "nukateams-gun-lib-998474",
    "occultism-361026",
    "olympus-mythology-1667111",
    "open-loader-354339",
    "oritech-1030830",
    "owo-lib-532610",
    "parcool-482378",
    "parcoolxsable-1660330",
    "patchouli-306770",
    "pehkui-319596",
    "perception-1112793",
    "pkgbadges-889895",
    "pkgs-regalia-1754614",
    "placebo-283644",
    "platform-997634",
    "player-animation-library-1283899",
    "playeranimator-658587",
    "pneumaticcraft-repressurized-281849",
    "pocket-1672138",
    "pollution-of-the-realms-269973",
    "potionsmaster-356801",
    "power-grid-1321420",
    "presence-footsteps-neoforge-1390302",
    "prickle-1023259",
    "primal-magick-545271",
    "productivebees-377897",
    "project-red-core-228702",
    "project-red-expansion-229048",
    "puzzles-lib-495476",
    "pym-1716583",
    "quark-243121",
    "radical-cobblemon-trainers-api-1152792",
    "railcraft-reborn-901491",
    "rainboows-1121832",
    "rctmod-1009534",
    "reactive-815568",
    "refined-storage-243076",
    "refined-storage-jei-integration-1230497",
    "reliable-emi-1411826",
    "relics-mod-445274",
    "reliquary-reincarnations-241319",
    "replicatefantasy-1821156",
    "replication-638351",
    "replication-ae2-bridge-1264781",
    "resourceful-config-714059",
    "resourceful-lib-570073",
    "revelationary-656526",
    "rhino-416294",
    "sable-1312371",
    "sable-schematic-tool-1526951",
    "security-craft-64760",
    "selene-499980",
    "serene-seasons-291874",
    "shatterbyte-lib-916747",
    "shieldgrid-1569227",
    "simple-voice-chat-416089",
    "simply-jetpacks-2-251792",
    "sizeable-foliage-1601832",
    "skeleton-horse-spawn-346219",
    "smartbrainlib-661293",
    "smithing-template-viewer-1133580",
    "sophisticated-backpacks-422301",
    "sophisticated-core-618298",
    "sophisticated-storage-619320",
    "sophisticated-storage-in-motion-1166930",
    "spark-361579",
    "spectrum-556967",
    "spice-of-life-berry-edition-1591480",
    "star-worm-core-1878823",
    "star-worm-economy-839742",
    "starcatcher-1357603",
    "structurify-1087551",
    "structurize-298744",
    "super-factory-manager-306935",
    "supplementaries-412082",
    "synaxis-1526348",
    "tacz-1-21-1-1353462",
    "tacz-mechanics-1490290",
    "tfmg-community-edition-1653026",
    "the-awakening-1565092",
    "the-bumblezone-forge-362479",
    "the-twilight-forest-227639",
    "theurgy-430636",
    "theurgy-kubejs-963206",
    "tidy-pockets-1709849",
    "titam-library-1862541",
    "titanium-287342",
    "townstead-1464195",
    "towntalk-900364",
    "transfer-labels-1184406",
    "travelers-backpack-321117",
    "tropicraft-254794",
    "unium-1771317",
    "unlit-campfire-417553",
    "upgrade-aquatic-326895",
    "uranus-1010827",
    "vampirism-become-a-vampire-233029",
    "vanillabackport-417430",
    "vaskars-remains-1708269",
    "viltrumite-flight-1528087",
    "vortylib-1578928",
    "wds-selling-bin-1483881",
    "weavers-paradise-1334789",
    "what-are-they-up-to-945479",
    "woot-revived-1337238",
    "xaeros-minimap-263420",
    "xaeros-world-map-317780",
    "xycraft-653786",
    "yacl-667299",
    "zerocore-247921",
    "zeta-968868",
    "zombie-horse-spawn-345692",
)

// Mods that are only loaded when onlyMods names them. Accessories can't be loaded together with all the others,
// Dimension Stacking needs Better Cubic Chunks, which changes the worlds, and Deep Seas needs Sodium in the mods folder
val namedMods = listOf(
    // Does not start without thematic-superheroes, which has the effects of its guns
    "thematic-api-1416960",
    "thematic-superheroes-334893",
    "accessories-938917",
    "accessories-compat-layer-1315611",
    "better-cubic-chunks-1730932",
    "create-deep-seas-1533137",
    "dimension-stacking-1833862",
    "lithium-360438",
)

// Mods that stay on one version, "<slug>-<project id>" to file id
val lockedMods = mapOf<String, String>(
    // "<slug>-<project id>" to "<file id>",
    "epic-fight-mod-405076" to "8175609", // 21.17.3.1, the last version that leaks
    "minecraft-comes-alive-reborn-535291" to "10609015", // 7.8.6, the newest version that Townstead 0.8.3 accepts
    // 3.16.5, Malum does not load with 4.0.0
    "irons-spells-n-spellbooks-855414" to "10427295",
    "reconnectible-chains-1451848" to "9820289", // 2.6.1, the last version that leaks
)
require(instanceMods.none { it in lockedMods }) { "In both instanceMods and lockedMods: ${instanceMods.filter { it in lockedMods }}" }

// Mods that are only loaded by some of the runs, the others are loaded by all of them
val runOnlyMods = mapOf(
    "just-enough-professions-jep-417645" to listOf(jeiRuntimeOnly),
    "ftb-jei-extras-1103259" to listOf(jeiRuntimeOnly),
    "emi-580555" to listOf(emiRuntimeOnly, emiServerRuntimeOnly),
    "emi-loot-681783" to listOf(emiRuntimeOnly, emiServerRuntimeOnly),
    "reliable-emi-1411826" to listOf(emiRuntimeOnly, emiServerRuntimeOnly),
    "bobby-reneoforged-1538660" to listOf(jeiRuntimeOnly, emiRuntimeOnly),
    "entity-model-features-844662" to listOf(jeiRuntimeOnly, emiRuntimeOnly),
    "entity-texture-features-fabric-568563" to listOf(jeiRuntimeOnly, emiRuntimeOnly),
)

// Mods that are not on CurseForge, "<slug>" to the version id of Modrinth. Only for the clients, a server crashes with them
val modrinthMods = mapOf(
    // 0.8.16
    "gigeresque" to "XHeKEYXh",
    // 2.1.4
    "item-interactions-mod" to "EJDiGrxp",
)
// A typo would silently load the mod in all runs
(runOnlyMods.keys - instanceMods - lockedMods.keys).let { require(it.isEmpty()) { "Only in runOnlyMods: $it" } }

apply(from = rootProject.file("gradle/newest-mods.gradle.kts"))
@Suppress("UNCHECKED_CAST")
val newestMods = extra["newestMods"] as (Collection<String>, String, Int) -> Map<String, String>

// "<slug>-<project id>" to file id. Lazy, so a plain build does not ask CurseForge
val devRunMods: Map<String, String> by lazy {
    if (devMods == "minimal") {
        emptyMap()
    } else if (onlyMods == null) {
        newestMods(instanceMods, minecraftVersion, 6) + lockedMods
    } else {
        val all = newestMods(instanceMods + namedMods, minecraftVersion, 6) + lockedMods
        val unknown = onlyMods - all.keys.map { it.substringBeforeLast("-") }.toSet() - modrinthMods.keys
        require(unknown.isEmpty()) { "Unknown onlyMods: $unknown" }
        all.filterKeys { it.substringBeforeLast("-") in onlyMods }
    }
}

// Jars that are only published inside another mod. Missing ones are copied to the "libs" folder when Gradle syncs
fun copyToLibs(jar: String, outerJar: () -> File) {
    if (file("libs/$jar").isFile) return
    val outer = outerJar()
    zipTree(outer).matching { include("META-INF/jarjar/$jar") }.singleFile.copyTo(file("libs/$jar"))
    logger.lifecycle("Copied $jar from ${outer.name} to libs")
}
mapOf(
    "AdditionalEntityAttributes-2.0.0+1.21.1-neoforge.jar" to "curse.maven:all-the-arcanist-gear-1094032:6928639",
    "com.enderio.enderio-machines-7.1.8-alpha.jar" to "curse.maven:ender-io-64578:6363527",
    "com.enderio.enderio-base-8.0.4-alpha.jar" to "curse.maven:ender-io-64578:7036575",
    "org.confluence.lib.confluence_magic_lib-0.0.1.jar" to "maven.modrinth:confluence:Vtd8PeOW",
    "flywheel-neoforge-1.21.1-1.0.4.jar" to "curse.maven:create-328085:6641610",
    "Ponder-NeoForge-1.21.1-1.0.46.jar" to "curse.maven:create-328085:6323264",
    "dev.eriksonn.aeronautics.aeronautics-neoforge-1.21.1-1.3.3.jar" to "curse.maven:create-aeronautics-676721:9711672",
    "dev.simulated_team.simulated.simulated-neoforge-1.21.1-1.3.3.jar" to "curse.maven:create-aeronautics-676721:9711672",
    "createthrusters-2.2.4.jar" to "curse.maven:create-aeronautics-gadgets-and-gizmos-1537945:10448926",
    "gadgetsngizmos-2.2.4.jar" to "curse.maven:create-aeronautics-gadgets-and-gizmos-1537945:10448926",
    "veil-neoforge-1.21.1-4.3.2.jar" to "curse.maven:sable-1312371:8673825",
    "sable-companion-common-1.21.1-1.6.0.jar" to "curse.maven:sable-1312371:8673825",
    "xaerolib-neoforge-1.21.1-1.0.45.jar" to "curse.maven:xaeros-minimap-263420:7412188",
).forEach { (jar, mod) ->
    copyToLibs(jar) { configurations.detachedConfiguration(dependencies.create("$mod@jar")).singleFile }
}
// This one is inside the Ender IO jar copied above
copyToLibs("com.enderio.endercore-8.0.4-alpha.jar") { file("libs/com.enderio.enderio-base-8.0.4-alpha.jar") }

// Immersive Vehicles opens a screen all the time when it has no vehicle pack, and it only finds them in the mods folder.
// The pack can't be loaded without the mod
val vehiclePack = file("${if (onlyMods == null) "runs/client" else "runs/client-few"}/mods/MTS-Official-Pack-1.21.1-V30.jar")
if (devMods == "instance" && (onlyMods == null || "minecraft-transport-simulator" in onlyMods)) {
    if (!vehiclePack.isFile) {
        configurations.detachedConfiguration(
            dependencies.create("curse.maven:transport-simulator-official-vehicle-set-292217:10156204@jar")
        ).singleFile.copyTo(vehiclePack)
    }
} else {
    vehiclePack.delete()
}

dependencies {
    // The heap dump analyzer of /atl find_leaks
    jarJar(project(":heapleaks"))
    implementation(project(":heapleaks"))

    annotationProcessor("com.github.bawnorton.mixinsquared:mixinsquared-common:0.3.9")?.let {
        compileOnly(it)
    }
    jarJar("com.github.bawnorton.mixinsquared:mixinsquared-neoforge:0.3.9")?.let {
        implementation(it)
    }

    // Mod versions are in gradle/mods-1.21.1.toml
    compileMods.forEach { compileOnly(it) }

    // KubeJS adds interfaces to Minecraft classes, so it needs its own options
    implementation("dev.latvian.mods:kubejs-neoforge:2101.7.1-build.181") {
        isTransitive = false
        interfaceInjectionData(this)
    }
    implementation("dev.latvian.mods:rhino:2101.2.5-build.54")
    runtimeOnly("dev.latvian.mods:kubejs-neoforge:2101.7.2-build.374") {
        isTransitive = false
    }
    runtimeOnly("dev.latvian.mods:rhino:2101.2.8-build.91")

    // Jars from the "libs" folder, copied there above
    compileOnly("blank:AdditionalEntityAttributes:2.0.0+1.21.1-neoforge")
    compileOnly("blank:com.enderio.enderio-machines:7.1.8-alpha")
    compileOnly("blank:com.enderio.enderio-base:8.0.4-alpha")
    compileOnly("blank:com.enderio.endercore:8.0.4-alpha")
    compileOnly("blank:org.confluence.lib.confluence_magic_lib:0.0.1")
    compileOnly("blank:flywheel-neoforge:1.21.1:1.0.4")
    compileOnly("blank:Ponder-NeoForge:1.21.1:1.0.46")
    compileOnly("blank:dev.eriksonn.aeronautics.aeronautics-neoforge:1.21.1:1.3.3")
    compileOnly("blank:dev.simulated_team.simulated.simulated-neoforge:1.21.1:1.3.3")
    compileOnly("blank:createthrusters:2.2.4")
    compileOnly("blank:gadgetsngizmos:2.2.4")
    compileOnly("blank:veil-neoforge:1.21.1:4.3.2")
    compileOnly("blank:sable-companion-common:1.21.1:1.6.0")
    compileOnly("blank:xaerolib-neoforge:1.21.1:1.0.45")
}

// Mods loaded by the dev runs, see devMods above
if (devMods == "instance") {
    modrinthMods.filterKeys { onlyMods == null || it in onlyMods }.forEach { (mod, versionId) ->
        listOf(jeiRuntimeOnly, emiRuntimeOnly).forEach {
            it.dependencies.add(dependencies.create("maven.modrinth:$mod:$versionId"))
        }
    }
}
(listOf(configurations.runtimeOnly.get()) + runOnlyMods.values.flatten()).distinct().forEach { configuration ->
    configuration.dependencies.addAllLater(provider {
        devRunMods
            .filterKeys { configuration in (runOnlyMods[it] ?: listOf(configurations.runtimeOnly.get())) }
            .map { (mod, fileId) -> dependencies.create("curse.maven:$mod:$fileId") }
    })
}

tasks {
    processResources {
        val replaceProperties = mapOf(
            "minecraft_version" to minecraftVersion,
            "minecraft_version_range" to minecraftVersionRange,
            "neo_version" to neoVersion,
            "neo_version_range" to neoVersionRange,
            "loader_version_range" to loaderVersionRange,
            "mod_id" to modId,
            "mod_name" to modName,
            "mod_license" to modLicense,
            "mod_version" to modVersion,
            "mod_authors" to modAuthors,
            "mod_description" to modDescription,
            "iss_version_range" to issVersionRange,
            "railcraft_version_range" to railcraftVersionRange,
            "geckolib_version_range" to geckolibVersionRange,
            "entityculling_version_range" to entityCullingVersionRange,
            "dummmmmmy_version_range" to dummmmmmyVersionRange,
            "pneumaticcraft_version_range" to pneumaticcraftVersionRange,
            "ambientsounds_version_range" to ambientsoundsVersionRange,
            "occultism_version_range" to occultismVersionRange
        )

        inputs.properties(replaceProperties)
        filesMatching(listOf("META-INF/neoforge.mods.toml")) {
            expand(replaceProperties)
        }
    }
    compileJava {
        options.encoding = "UTF-8"
    }
    jar {
        manifest {
            attributes(
                mapOf(
                    // "FMLModType" to "LIBRARY",
                    "Specification-Title" to modName,
                    "Specification-Vendor" to "Uncandango",
                    "Specification-Version" to modVersion,
                    "Implementation-Title" to modName,
                    "Implementation-Version" to modVersion,
                    "Implementation-Vendor" to "Uncandango",
                    "Implementation-Timestamp" to LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                )
            )
        }
    }
}

tasks.register<Jar>("leaktestJar") {
    archiveBaseName = "atlleaktest"
    destinationDirectory = layout.buildDirectory.dir("leaktest")
    from(leaktestSourceSet.output)
}

publishing {
    publications {
        register<MavenPublication>("mavenJava") {
            from(components.getByName("java"))
        }
    }
    repositories {
        maven("file://$projectDir/repo")
    }
}

