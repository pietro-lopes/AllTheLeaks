import org.gradle.jvm.tasks.Jar
import net.neoforged.moddevgradle.legacyforge.tasks.RemapJar
import java.io.IOException
import java.nio.file.Files
import java.time.Instant
import java.time.format.DateTimeFormatter

plugins {
    id("dev.kikugie.stonecutter")
    java
    idea
    `maven-publish`
    id("net.neoforged.moddev.legacyforge")
    id("com.diffplug.spotless") version "8.12.0"
}

val minecraftVersion = property("minecraftVersion") as String
val minecraftVersionRange = property("minecraftVersionRange") as String
val forgeVersion = property("forgeVersion") as String
val forgeVersionRange = property("forgeVersionRange") as String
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
val geckolibVersionRange = property("geckolibVersionRange") as String
val moonlightVersionRange = property("moonlightVersionRange") as String

repositories {
    mavenCentral()
    exclusiveContent {
        forRepository {
            maven("https://cursemaven.com")
        }
        filter {
            includeGroup("curse.maven")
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
        name = "GTCEu Maven"
        url = uri("https://maven.gtceu.com")
        content {
            includeGroup("com.gregtechceu.gtceu")
        }
    }

    maven { url = uri("https://maven.firstdarkdev.xyz/snapshots") } // LDLib

    maven { // Flywheel
        url = uri("https://maven.tterrag.com/")
        content {
            // need to be specific here due to version overlaps
            // includeGroup("com.jozufozu.flywheel")
            includeGroup("com.tterrag.registrate")
            includeGroup("com.simibubi.create")
        }
    }

    maven { url = uri("https://maven.terraformersmc.com/releases/") } // Mod Menu, EMI

    maven { url = uri("https://api.modrinth.com/maven") } // LazyDFU, Jade

    maven {
        url = uri("https://maven.blamejared.com/")
    }

    maven("https://maven.bawnorton.com/releases") {
        content {
            includeGroup("com.github.bawnorton.mixinsquared")
        }
    }

    maven {
        url = uri("https://maven.shedaniel.me/")
        content {
            includeGroup("me.shedaniel")
            includeGroup("me.shedaniel.cloth")
            includeGroup("dev.architectury")
        }
    }

    maven {
        url = uri("https://packages.jetbrains.team/maven/p/ij/intellij-dependencies")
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
            includeModule("com.eliotlash.mclib", "mclib")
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
val mod = extra["mod"] as (String) -> String
@Suppress("UNCHECKED_CAST")
val compileMods = extra["compileMods"] as List<String>

java.toolchain.languageVersion = JavaLanguageVersion.of(17)

sourceSets {
    main {
        resources.srcDir("src/generated/resources")
    }
    // Main plus the client only mods, used by the client runs
    create("client") {
        compileClasspath += sourceSets.main.get().compileClasspath
        runtimeClasspath += sourceSets.main.get().runtimeClasspath
    }
}

// Loads only these mods in the dev runs, for a quick test of a few: -PonlyMods=<slug>,<slug>. They come from instanceMods
// and lockedMods, and the mods they need have to be named too
val onlyMods = (findProperty("onlyMods") as String?)?.split(",")?.map { it.trim() }

// A separate dev-only mod that plays through a test world for /atl find_leaks, see src/leaktest/README.md.
// It is not part of the released jar. Build it with :1.20.1:reobfLeaktestJar, or add -PleakTest to a client run
val leaktestSourceSet = sourceSets.create("leaktest") {
    // The mods are there for the API of JEI
    compileClasspath += sourceSets.main.get().output + sourceSets.main.get().compileClasspath
}
val leakTest = hasProperty("leakTest")

val mc = minecraftVersion
val fg = forgeVersion
legacyForge {
    enable {
        forgeVersion = "$mc-$fg"
        // On by default when CI is set, but our access transformer is not applied to the classes of Forge then
        isDisableRecompilation = false
    }
    addModdingDependenciesTo(leaktestSourceSet)
    runs {
        register("client") {
            client()
            sourceSet = sourceSets.getByName("client")
        }
        // Run this to bypass all the Too Early Config Errors
        register("client-production") {
            client()
            sourceSet = sourceSets.getByName("client")
            jvmArgument("-Dproduction")
        }
        register("client2-production") {
            client()
            sourceSet = sourceSets.getByName("client")
            jvmArgument("-Dproduction")
            programArguments.addAll("--username", "Dev2")
        }
        register("server") {
            server()
            gameDirectory = file(if (onlyMods == null) "runs/server" else "runs/server-few")
            jvmArgument("-Dproduction")
        }

        configureEach {
            //logLevel = org.slf4j.event.Level.DEBUG
            systemProperty("forge.logging.console.level", "debug")
            systemProperty("forge.logging.markers", "LOADING")
            //loggingConfigFile
            jvmArgument("-XX:+DisableExplicitGC") // Test gc command
            // Set another limit with -PmaxMemory=<MB>, to run a server and a client at the same time
            jvmArgument("-Xmx${findProperty("maxMemory") ?: 5000}m")
            // AllowEnhancedClassRedefinition only exists on the JetBrains Runtime
            jvmArgument("-XX:+IgnoreUnrecognizedVMOptions")
            jvmArgument("-XX:+AllowEnhancedClassRedefinition")
            jvmArgument("-Dgeckolib.disable_examples=true")
            if (type.get().startsWith("client")) {
                programArguments.addAll("--width", if (leakTest) "854" else "1920", "--height", if (leakTest) "480" else "1080")
                gameDirectory = file(if (onlyMods == null) "runs/client" else "runs/client-few")
                systemProperty("mixin.debug.export", "true")
                systemProperty("alltheleaks.indev", "true")
                jvmArguments.addAll(
                    "-XX:+UnlockExperimentalVMOptions",
                    "-XX:+UseG1GC",
                    "-XX:G1NewSizePercent=20",
                    "-XX:G1ReservePercent=20",
                    "-XX:MaxGCPauseMillis=50",
                    "-XX:G1HeapRegionSize=32M"
                )
                //jvmArgument("-Xlog:safepoint:file=safepoint.log::filecount=0")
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

mixin {
    add(sourceSets.main.get(),"alltheleaks.refmap.json")
    config("alltheleaks.mixins.json")
    add(leaktestSourceSet, "atlleaktest.refmap.json")
    if (leakTest) config("atlleaktest.mixins.json")
}

afterEvaluate {
    tasks.withType(Jar::class).matching { it.name != "leaktestJar" }.configureEach {
        manifest.attributes(
            mapOf(
            "MixinConfigs" to "alltheleaks.mixins.json",
            "Specification-Title" to "AllTheLeaks-$minecraftVersion",
            "Specification-Vendor" to modAuthors,
            "Specification-Version" to modVersion,
            "Implementation-Title" to "AllTheLeaks-$minecraftVersion",
            "Implementation-Version" to project.version,
            "Implementation-Vendor" to modAuthors,
            "Implementation-Timestamp" to DateTimeFormatter.ISO_INSTANT.format(Instant.now())
        ))
    }
}

// Which mods the dev runs load, set with -PdevMods=<mode> or in gradle.properties:
//   minimal  - only this mod and the libraries it needs
//   instance - the mods of instanceMods and lockedMods, or the ones in onlyMods
val devMods = findProperty("devMods") as String? ?: "instance"
require(devMods in listOf("minimal", "instance")) { "Unknown devMods \"$devMods\", use minimal or instance" }

// Mods loaded in their newest file, alphas included, for this version of Minecraft, as "<slug>-<project id>".
// The ones that are commented out can't be loaded
val instanceMods = listOf(
    // "accessories-938917",
    // "accessories-cc-layer-1005683", // has its own Curios
    "aaa-particles-979809",
    "adaptive-performance-tweaks-450269",
    "aether-255308",
    "alchemylib-293426",
    "alexs-mobs-426558",
    "alienevo-1222749",
    "applied-energistics-2-223794",
    "applied-energistics-2-wireless-terminals-459929",
    "appliede-tps-fix-1571176",
    "archery-expansion-1164945",
    "architectury-api-419699",
    "areas-391701",
    "ars-elemental-561470",
    "ars-nouveau-401955",
    "athena-841890",
    "badpackets-615134",
    "balm-531761",
    "bclib-forge-1435106",
    "beans-backpacks-946775",
    "betterf3-401648",
    "blockui-522992",
    "blood-magic-224791",
    "blue-skies-312918",
    "blueprint-382216",
    "bobby-reforged-883502",
    "book-of-dragons-1413424",
    "bossesrise-1314084",
    "botania-225643",
    "brandons-core-231382",
    "caelus-308989",
    "cardinal-lib-1657010",
    "cb-multipart-258426",
    "chemlib-340666",
    "chunky-pregenerator-forge-485681",
    "citadel-331936",
    "clientsort-1049891",
    "clockworklib-1009328",
    "cloth-config-348521",
    "codechicken-lib-1-8-242818",
    "cofh-core-69162",
    "collective-342584",
    "common-capabilities-247007",
    "connectivity-470193",
    "copycats-968398",
    "corail-tombstone-243707",
    "coroutil-237749",
    "corpse-316582",
    "crafting-tweaks-233071",
    "crafttweaker-239197",
    "crash-utilities-371813",
    "crawl-on-demand-876210",
    "create-328085",
    "create-mobile-packages-1232978",
    "createaddition-439890",
    "cucumber-272335",
    "cupboard-326652",
    "curios-309927",
    "customnpcs-unofficial-1052708",
    "cyclops-core-232758",
    "datapack-anvil-432817",
    "dawn-of-the-flood-965825",
    "diegesis-1790227",
    "difficulty-lock-390886",
    "discord-chat-connect-1198238",
    "domestication-innovation-591149",
    "domum-ornamentum-527361",
    "draconic-evolution-223565",
    "dynamic-lights-227874",
    "dynamictrees-252818",
    "easy-mob-farm-563464",
    "easy-piglins-419372",
    "easy-villagers-400514",
    "ecliptic-seasons-1118306",
    "elemental-craft-395158",
    "elenai-dodge-2-442962",
    // "elytra-trims-876199", // its mixins only have the names of the released game
    "embeddium-908741",
    "emi-580555",
    "emi-loot-681783",
    "ender-io-64578",
    "endfield-industry-1364504",
    "enhanced-block-entities-reloaded-1620400",
    "enigmatic-legacy-336184",
    "epic-fight-mod-405076",
    "evilcraft-74610",
    "ewewukeks-musket-mod-354562",
    "fabridge-1034994",
    "fancy-tab-sections-1537163",
    "fantastic-wings-1370532",
    "fauna-engine-1766276",
    "ferritecore-429235",
    "findme-291936",
    "fire-spread-tweaks-446366",
    "fluffy-fur-1097456",
    "forbidden-arcanus-309858",
    "forestry-community-edition-1056828",
    "forgified-fabric-api-889079",
    "ftb-library-forge-404465",
    "fzzy-config-1005914",
    "fzzy-config-1005914",
    "geckolib-388172",
    "glitchcore-955399",
    "gregtechceu-modern-890405",
    "guideme-1173950",
    "hexal-824725",
    "hexcasting-569849",
    "i-wanna-skate-695018",
    "ice-and-fire-dragons-264231",
    "iceberg-520110",
    "immersive-engineering-231951",
    "immersive-melodies-904471",
    "immersive-paintings-639584",
    "immersive-particles-1864443",
    "immersive-screens-animated-halloween-hologram-gui-1724311",
    "immersive-ui-1021685",
    "immersivemc-607017",
    "industrial-cigarette-factory-1784998",
    "inline-971167",
    "integrated-dynamics-236307",
    "integrated-tunnels-251389",
    "irons-lib-1492763",
    "irons-spells-n-spellbooks-855414",
    "irons-spells-n-spellbooks-restrictions-1330168",
    "island-wave-1905056",
    "jade-324717",
    "just-enough-archaeology-890755",
    "just-enough-resources-jer-240630",
    "kotlin-for-forge-351264",
    "kubejs-238086",
    "ldlib-626676",
    "legendary-tooltips-532127",
    "libtooltips-1370245",
    "libx-412525",
    "lightmans-currency-472521",
    // "mana-and-artifice-406360", // makes the logs WARN only
    "lithostitched-936015",
    "matlib-1681583",
    "mekanism-268560",
    "mezzconfig-1689768",
    "minecolonies-245506",
    "minecraft-comes-alive-reborn-535291",
    "minecraft-transport-simulator-286703",
    "modernfix-790626",
    "modonomicon-538392",
    "moreiotas-824728",
    "mouse-tweaks-60089",
    "mowzies-mobs-250498",
    "mru-669659",
    "munch-1729883",
    "mutant-monsters-852665",
    "mystical-agriculture-246640",
    "mythicbotany-400058",
    "nei-features-for-jei-1759425",
    "neo-eco-ae-extension-1460639",
    "neruina-851046",
    "nuclearcraft-neoteric-840010",
    "nukateams-gun-lib-998474",
    "occultism-361026",
    "oculus-581495", // Dawn of the Flood does not start without it
    "origins-forge-474438",
    "patchouli-306770",
    "paucal-597824",
    "perception-1112793",
    "phosphophyllite-412551",
    "pickable-pets-923601",
    "playeranimator-658587",
    "pneumaticcraft-repressurized-281849",
    "potion-blender-697859",
    "powah-rearchitected-633483",
    "powerborne-heroes-1480992",
    "prefab-246550",
    "presence-footsteps-forge-433068",
    "prism-lib-638111",
    "productivebees-377897",
    "profets-veinminer-1709829",
    "project-red-core-228702",
    "project-red-expansion-229048",
    "projecte-226410",
    "punchy-1374153",
    "puzzles-lib-495476",
    "questlog-1202066",
    "radiant-gear-602199",
    "railcraft-reborn-901491",
    "refined-storage-243076",
    "reliable-emi-1411826",
    "relics-mod-445274",
    "replicatefantasy-1821156",
    "replication-638351",
    "rhino-416294",
    "roundabout-the-jojo-mod-1115305",
    "sanity-descent-into-madness-876448",
    "selene-499980",
    "serene-seasons-291874",
    "sgjourney-689083",
    "shatterbyte-lib-916747",
    "shulkerboxtooltip-315811",
    // "simply-bows-1475770", // needs simply-tooltips
    // "simply-tooltips-1475755", // its mixins only have the names of the released game
    "simple-voice-chat-416089",
    "simply-jetpacks-2-251792",
    "skeleton-horse-spawn-346219",
    "small-ships-450659",
    "smart-particles-1420751",
    "smartbrainlib-661293",
    "sophisticated-core-618298",
    "sophisticated-storage-619320",
    "sophisticated-storage-in-motion-1166930",
    "sound-925889",
    "spark-361579",
    "star-worm-economy-839742",
    "structure-gel-api-378802",
    "structurify-1087551",
    "structurize-298744",
    "super-factory-manager-306935",
    "supplementaries-412082",
    "tacz-trol-armor-1588637",
    // "terrafirmacraft-302973", // crashes with serene-seasons, both redirect the same call in Biome
    // "tfc-volcanoes-962578", // its @Overwrite mixins break the run
    "the-lost-cities-269024",
    "the-twilight-forest-227639",
    "theurgy-430636",
    "threetag-palladium-963363",
    "titanium-287342",
    "tool-belt-260262",
    "touhou-little-maid-355044",
    "towntalk-900364",
    "transport-simulator-official-vehicle-set-292217",
    "travelers-backpack-321117",
    "tree-harvester-367178",
    "unium-1771317",
    "unlit-campfire-417553",
    "upgrade-aquatic-326895",
    "utilitix-463703",
    "valhelsia-core-416935",
    "wds-selling-bin-1483881",
    "what-are-they-up-to-945479",
    "woot-revived-1337238",
    "wunderlib-forge-1435097",
    "xaeros-minimap-263420",
    "xaeros-world-map-317780",
    "yacl-667299",
    "zeta-968868",
    "zombie-horse-spawn-345692",
)

// Mods that stay on one version, "<slug>-<project id>" to file id
val lockedMods = mapOf(
    "cold-sweat-506194" to "9391559", // ColdSweat-2.4.5.jar, its caches are different in 2.5
    "entity-model-features-844662" to "6922712", // entity_model_features_1.20.1-forge-3.0.1.jar
    "entity-texture-features-fabric-568563" to "6954759", // entity_texture_features_1.20.1-forge-7.0.2.jar
    "jei-238222" to "8576313", // jei-1.20.1-forge-15.35.0.175.jar
    "journeymap-32274" to "5789363", // journeymap-1.20.1-5.10.3-forge.jar
    "multi-piston-303278" to "5204918", // multipiston-1.20-1.2.43-RELEASE.jar, the newest file is 0.0.47-snapshot
    "spice-of-life-berry-edition-1591480" to "10519736", // SpiceOfLifeBerry-Forge-1.20.1-1.3.jar, the zip of 1.3.1 can't be remapped
    "starcatcher-1357603" to "10623129", // starcatcher-6.3.1-FORGE-1.20.1.jar, newer files need a newer JEI
)
require(instanceMods.none { it in lockedMods }) { "In both instanceMods and lockedMods: ${instanceMods.filter { it in lockedMods }}" }

// Mods that are only loaded by the client runs, they crash the server
val clientOnlyMods = setOf(
    "bobby-reforged-883502",
    "perception-1112793",
    "entity-model-features-844662",
    "entity-texture-features-fabric-568563",
)

// Immersive Vehicles packs, the mod only finds them in the "mods" folder of the run
val vehiclePacks = setOf("transport-simulator-official-vehicle-set-292217")

// A typo would silently load the mod like the others
(clientOnlyMods + vehiclePacks - instanceMods - lockedMods.keys).let { require(it.isEmpty()) { "Only in clientOnlyMods or vehiclePacks: $it" } }

apply(from = rootProject.file("gradle/newest-mods.gradle.kts"))
@Suppress("UNCHECKED_CAST")
val newestMods = extra["newestMods"] as (Collection<String>, String, Int) -> Map<String, String>

// "<slug>-<project id>" to file id. Lazy, so a plain build does not ask CurseForge
val devRunMods: Map<String, String> by lazy {
    if (devMods == "minimal") {
        emptyMap()
    } else {
        val all = newestMods(instanceMods, minecraftVersion, 1) + lockedMods
        val unknown = onlyMods.orEmpty() - all.keys.map { it.substringBeforeLast("-") }.toSet()
        require(unknown.isEmpty()) { "Unknown onlyMods: $unknown" }
        if (onlyMods == null) all else all.filterKeys { it.substringBeforeLast("-") in onlyMods }
    }
}

fun modsOfRuns(filter: (String) -> Boolean) = provider {
    devRunMods.filterKeys(filter).map { (mod, fileId) -> dependencies.create("curse.maven:$mod:$fileId") }
}

// Jars that are only published inside another mod. Missing ones are copied to the "libs" folder when Gradle syncs
mapOf(
    "flywheel-forge-1.20-0.6.9-4.jar" to mod("create"),
    "mclib-20.jar" to mod("geckolib"),
    "fabric-networking-api-v1-1.3.11+503a202477.jar" to mod("forgified-fabric-api"),
    "apoli-forge-1.20.1-2.9.0.8.jar" to mod("origins"),
    "profet_blocklook-1.20.1-forge-0.1.36.jar" to mod("profets-veinminer"),
    "xaerolib-forge-1.20.1-1.0.45.jar" to mod("xaeros-minimap"),
).filterKeys { !file("libs/$it").isFile }.forEach { (jar, outerMod) ->
    val outerJar = configurations.detachedConfiguration(dependencies.create("$outerMod@jar")).singleFile
    zipTree(outerJar).matching { include("META-INF/jarjar/$jar") }.singleFile.copyTo(file("libs/$jar"))
    logger.lifecycle("Copied $jar from ${outerJar.name} to libs")
}

val vehiclePackJars = configurations.detachedConfiguration().apply {
    isTransitive = false
    dependencies.addAllLater(modsOfRuns { it in vehiclePacks })
}
legacyForge.runs.configureEach {
    val run = this
    val suffix = name.replaceFirstChar(Char::uppercase)
    // Packs of another version or mode, other jars in the folder are not ours
    val deleteOldPacks = tasks.register<Delete>("deleteOldVehiclePacksFor$suffix") {
        val packJars: FileCollection = vehiclePackJars
        delete(fileTree(run.gameDirectory.dir("mods")) {
            vehiclePacks.forEach { include("$it-*.jar") }
            exclude { element -> packJars.any { it.name == element.name } }
        })
    }
    taskBefore(tasks.register<Copy>("copyVehiclePacksFor$suffix") {
        dependsOn(deleteOldPacks)
        from(vehiclePackJars)
        into(run.gameDirectory.dir("mods"))
    })
}

// Mods added here are remapped like the ones in modRuntimeOnly
val modClientRuntimeOnly: Configuration = obfuscation.createRemappingConfiguration(configurations.getByName("clientRuntimeOnly"))

dependencies {
    // The heap dump analyzer of /atl find_leaks
    jarJar(project(":heapleaks"))
    implementation(project(":heapleaks"))

    // the f?
    compileOnly("org.jetbrains:annotations:24.1.0")
    // Lombok for Greg
    compileOnly("org.projectlombok:lombok:1.18.32")
    annotationProcessor("org.projectlombok:lombok:1.18.32")

    //Mixins (IDE is crashing with !!, using ?.let instead...)
    annotationProcessor("io.github.llamalad7:mixinextras-common:0.5.0")?.let {
       compileOnly(it)
    }
    jarJar("io.github.llamalad7:mixinextras-forge:0.5.0")?.let {
        implementation(it)
    }
    annotationProcessor("org.spongepowered:mixin:0.8.5:processor")

    annotationProcessor("com.github.bawnorton.mixinsquared:mixinsquared-common:0.3.9")?.let {
        compileOnly(it)
    }
    jarJar("com.github.bawnorton.mixinsquared:mixinsquared-forge:0.3.9")?.let {
        implementation(it)
    }

    "leaktestAnnotationProcessor"("org.spongepowered:mixin:0.8.5:processor")
    "leaktestAnnotationProcessor"("io.github.llamalad7:mixinextras-common:0.5.0")
    "leaktestCompileOnly"("io.github.llamalad7:mixinextras-common:0.5.0")

    // Mod versions are in gradle/mods-1.20.1.toml
    compileMods.forEach { modCompileOnly(it) }
    compileOnly(mod("modernfix"))

    // Jars from the "libs" folder, copied there above
    modCompileOnly("blank:flywheel-forge-1.20:0.6.9-4") // flywheel-forge-1.20.1-0.6.9-4.jar
    modCompileOnly("blank:fabric-networking-api-v1:1.3.11+503a202477")
    modCompileOnly("blank:apoli-forge-1.20.1:2.9.0.8")
    modCompileOnly("blank:profet_blocklook-1.20.1-forge:0.1.36")
    modCompileOnly("blank:xaerolib-forge-1.20.1:1.0.45")
}

// Mods loaded by the dev runs, see devMods above
modClientRuntimeOnly.dependencies.addAllLater(modsOfRuns { it in clientOnlyMods })
configurations.modRuntimeOnly.get().dependencies.addAllLater(modsOfRuns { it !in clientOnlyMods && it !in vehiclePacks })

// Not usable by itself, reobfLeaktestJar writes the one for modpacks
val leaktestJar = tasks.register<Jar>("leaktestJar") {
    archiveBaseName = "atlleaktest"
    destinationDirectory = layout.buildDirectory.dir("devlibs")
    manifest.attributes("MixinConfigs" to "atlleaktest.mixins.json")
    from(leaktestSourceSet.output)
}
tasks.register<RemapJar>("reobfLeaktestJar") {
    archiveBaseName = "atlleaktest"
    destinationDirectory = layout.buildDirectory.dir("leaktest")
    input = leaktestJar.flatMap { it.archiveFile }
    libraries.from(leaktestSourceSet.compileClasspath)
    obfuscation.configureNamedToSrgOperation(remapOperation)
}
// Both remap tasks read the mixin mappings of every source set
tasks.withType<RemapJar>().configureEach {
    dependsOn(tasks.compileJava, tasks.named("compileLeaktestJava"))
}

/** Links the jars under short names. The remap tasks pass each one as an argument, and Windows limits the length of the command */
abstract class LinkLibraries : DefaultTask() {
    @get:Classpath
    abstract val libraries: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val directory: DirectoryProperty

    @TaskAction
    fun link() {
        val target = directory.get().asFile
        target.listFiles()?.forEach { it.delete() }
        libraries.files.filter { it.isFile }.forEachIndexed { index, jar ->
            val link = target.resolve("%03d.jar".format(index)).toPath()
            try {
                Files.createLink(link, jar.toPath())
            } catch (_: IOException) {
                // Gradle's cache is on another drive
                Files.copy(jar.toPath(), link)
            }
        }
    }
}
// Elsewhere the remap tasks get the jars themselves
if (System.getProperty("os.name").startsWith("Windows")) {
    val linkLibraries = tasks.register<LinkLibraries>("linkLibraries") {
        libraries.from(leaktestSourceSet.compileClasspath)
        directory = layout.buildDirectory.dir("libs-short")
    }
    val shortLibraries = files(linkLibraries.map { it.directory.asFileTree })
    tasks.named<RemapJar>("reobfJar") { libraries.setFrom(shortLibraries) }
    tasks.named<RemapJar>("reobfLeaktestJar") { libraries.setFrom(sourceSets.main.get().output, shortLibraries) }
}

tasks {
    processResources {
        val replaceProperties = mapOf(
            "minecraft_version" to minecraftVersion,
            "minecraft_version_range" to minecraftVersionRange,
            "forge_version" to forgeVersion,
            "forge_version_range" to forgeVersionRange,
            "loader_version_range" to loaderVersionRange,
            "mod_id" to modId,
            "mod_name" to modName,
            "mod_license" to modLicense,
            "mod_version" to modVersion,
            "mod_authors" to modAuthors,
            "mod_description" to modDescription,
            "geckolib_version_range" to geckolibVersionRange,
            "moonlight_version_range" to moonlightVersionRange
        )

        inputs.properties(replaceProperties)
        filesMatching(listOf("META-INF/mods.toml")) {
            expand(replaceProperties)
        }
    }
    compileJava {
        options.encoding = "UTF-8"
    }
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

idea {
    module {
        isDownloadJavadoc = true
        isDownloadSources = true
    }
}
