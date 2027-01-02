plugins {
    id("dev.kikugie.stonecutter")
    id("java-library")
    id("maven-publish")
    id("net.neoforged.moddev")
    idea
    id("com.diffplug.spotless") version "8.12.0"
}

val minecraftVersion = property("minecraft_version") as String
val minecraftVersionRange = property("minecraft_version_range") as String
val neoVersion = property("neo_version") as String
val neoVersionRange = property("neo_version_range") as String
val modId = property("mod_id") as String
val modName = property("mod_name") as String
val modLicense = property("mod_license") as String
val modVersion = property("mod_version") as String
val modGroupId = property("mod_group_id") as String

version = modVersion
group = modGroupId

sourceSets.named("main") {
    // Relative to this version, so Stonecutter adds src/neoforge/java of the root project and processes it
    java.srcDir("src/neoforge/java")
    resources {
        srcDir("src/generated/resources")
        exclude("src/generated/**/.cache")
    }
}

// Used by the client and server runs, so the mods of instanceMods stay out of the data and game test runs
val instanceSourceSet = sourceSets.create("instance") {
    compileClasspath += sourceSets.main.get().output
    runtimeClasspath += sourceSets.main.get().output
}

// A separate dev-only mod that plays through a test world for /atl find_leaks, see src/leaktest/README.md.
// It is not part of the released jar. Build it with :26.1.2:leaktestJar, or add -PleakTest to a client run
val leaktestSourceSet = sourceSets.create("leaktest") {
    // The mods are there for the API of JEI
    compileClasspath += sourceSets.main.get().output + sourceSets.main.get().compileClasspath
}
val leakTest = hasProperty("leakTest")

// Loads only these mods in the client and server runs, for a quick test of a few: -PonlyMods=<slug>,<slug>. They come
// from instanceMods, lockedMods and modrinthMods, and the mods they need have to be named too
val onlyMods = (findProperty("onlyMods") as String?)?.split(",")?.map { it.trim() }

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

    maven("https://maven.bawnorton.com/releases") {
        content {
            includeGroup("com.github.bawnorton.mixinsquared")
        }
    }

    maven("https://maven.blamejared.com/") {
        // location of the maven that hosts JEI files since January 2023
        name = "Jared's maven"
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
}

apply(from = rootProject.file("gradle/open-issues.gradle.kts"))
apply(from = rootProject.file("gradle/integrity-checks.gradle.kts"))
apply(from = rootProject.file("gradle/fixes.gradle.kts"))
apply(from = rootProject.file("gradle/mod-list.gradle.kts"))
@Suppress("UNCHECKED_CAST")
val mod = extra["mod"] as (String) -> String
@Suppress("UNCHECKED_CAST")
val compileMods = extra["compileMods"] as List<String>

java.toolchain.languageVersion = JavaLanguageVersion.of(25)

neoForge {
    version = neoVersion
    addModdingDependenciesTo(instanceSourceSet)
    addModdingDependenciesTo(leaktestSourceSet)

    runs {
        register("client") {
            client()
            sourceSet = instanceSourceSet
            systemProperty("neoforge.enabledGameTestNamespaces", modId)
        }

        register("server") {
            server()
            sourceSet = instanceSourceSet
            gameDirectory = file(if (onlyMods == null) "runs/server" else "runs/server-few")
            programArgument("--nogui")
            systemProperty("neoforge.enabledGameTestNamespaces", modId)
        }

        register("gameTestServer") {
            gameDirectory = file("runs/server")
            type = "gameTestServer"
            systemProperty("neoforge.enabledGameTestNamespaces", modId)
        }

        register("data") {
            clientData()
            programArguments.addAll(
                "--mod", modId,
                "--all",
                "--output", file("src/generated/resources").absolutePath,
                "--existing", file("src/main/resources").absolutePath
            )
        }

        configureEach {
            logLevel = org.slf4j.event.Level.DEBUG
            // Set another limit with -PmaxMemory=<MB>, to run a server and a client at the same time
            jvmArgument("-Xmx${findProperty("maxMemory") ?: 5000}m")
            jvmArgument("-XX:+IgnoreUnrecognizedVMOptions")
            jvmArgument("-XX:+AllowEnhancedClassRedefinition")
            jvmArgument("-XX:+DisableExplicitGC")
            if (type.get().startsWith("client")) {
                programArguments.addAll("--width", "1920", "--height", "1080")
                gameDirectory = file(if (onlyMods == null) "runs/client" else "runs/client-few")
                systemProperty("alltheleaks.indev", "true")
                systemProperty("mixin.debug.export", "true")
                jvmArguments.addAll(
                    "-XX:+UnlockExperimentalVMOptions",
                    "-XX:+UseG1GC",
                    "-XX:G1NewSizePercent=20",
                    "-XX:G1ReservePercent=20",
                    "-XX:MaxGCPauseMillis=50",
                    "-XX:G1HeapRegionSize=32M"
                )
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
}

val localRuntime = configurations.create("localRuntime")
configurations.runtimeClasspath {
    extendsFrom(localRuntime)
}

// Which mods the client and server runs load, set with -PdevMods=<mode> or in gradle.properties:
//   minimal  - only this mod, JEI and the mods it is built with
//   instance - the mods of instanceMods and lockedMods
val devMods = findProperty("devMods") as String? ?: "instance"
require(devMods in listOf("minimal", "instance")) { "Unknown devMods \"$devMods\", use minimal or instance" }

// Mods loaded in their newest file, alphas included, for this version of Minecraft, as "<slug>-<project id>".
// The ones that are commented out can't be loaded
val instanceMods = listOf(
    "adaptive-performance-tweaks-450269",
    "all-the-tweaks-364120",
    "ambientsounds-254284",
    "another-config-manager-1719301",
    "apotheosis-313970",
    "apothic-attributes-898963",
    "applied-energistics-2-223794",
    "architectury-api-419699",
    "athena-841890",
    "badpackets-615134",
    "balm-531761",
    "better-advanced-tooltips-1637623",
    "better-compatibility-checker-551894",
    "building-gadgets-298187",
    "cb-multipart-258426",
    "chunky-pregenerator-forge-485681",
    "codechicken-lib-1-8-242818",
    "collective-342584",
    "configurable-1092048",
    "connectivity-470193",
    "context-matters-1265417",
    "cooking-for-blockheads-231484",
    "corail-tombstone-243707",
    "crafting-tweaks-233071",
    "creativecore-257814",
    "cupboard-326652",
    "curios-309927",
    "cyclops-core-232758",
    "dimstorage-353882",
    "easy-npc-core-1308987",
    "easy-villagers-400514",
    "edivadlib-638508",
    "ender-storage-1-8-245174",
    "entity-model-features-844662",
    "entity-texture-features-fabric-568563",
    "entityculling-448233",
    "evilcraft-74610",
    "fancy-tab-sections-1537163",
    "ferritecore-429235",
    "findme-291936",
    "ftb-chunks-forge-314906",
    "ftb-library-forge-404465",
    "ftb-quests-forge-289412",
    "ftb-teams-forge-404468",
    "fusion-connected-textures-854949",
    "geckolib-388172",
    "genetics-resequenced-1040563",
    "glitchcore-955399",
    "guideme-1173950",
    "iceandfire-ce-1040076",
    "iceberg-520110",
    "industrial-foregoing-266515",
    "inventory-tweaks-refoxed-976858",
    "iskanderts-library-1516512",
    "jade-324717",
    "jei-238222",
    "jonns-trophies-510170",
    "journeymap-32274",
    "jupiter-1072905",
    "just-another-witchery-remake-1125946",
    "just-dire-things-1002348",
    "just-enough-professions-jep-417645",
    "kotlin-for-forge-351264",
    "kubejs-238086",
    "libtooltips-1370245",
    "lithostitched-936015",
    "logistics-network-1448257",
    "lootr-361276",
    "mahou-tsukai-342543",
    "mezzconfig-1689768",
    "mffs-238546",
    "mmmmmmmmmmmm-225738",
    "modernfix-790626",
    "modonomicon-538392",
    "mouse-tweaks-60089",
    "mutant-monsters-852665",
    "neosync-1521718",
    "neruina-851046",
    "nodeworks-1528079",
    "occultism-361026",
    "oritech-1030830",
    "patchouli-306770",
    "pipe-graph-1494073",
    "placebo-283644",
    "primal-magick-545271",
    "productivebees-377897",
    "puzzles-lib-495476",
    "railcraft-reborn-901491",
    "reliquary-reincarnations-241319",
    "replicatefantasy-1821156",
    "replication-638351",
    "replication-ae2-bridge-1264781",
    "resourceful-lib-570073",
    "rhino-416294",
    // "security-craft-64760", // its OldMinecartBehaviorMixin crashes with the one of Railcraft Reborn
    "selene-499980",
    "serene-seasons-291874",
    "sg-economy-api-1446971",
    "shatterbyte-lib-916747",
    "simple-voice-chat-416089",
    "smithing-template-viewer-1133580",
    "sophisticated-core-618298",
    "sophisticated-inventory-interactions-1491239",
    "spark-361579",
    "starcatcher-1357603",
    "structurify-1087551",
    "super-factory-manager-306935",
    "supplementaries-412082",
    "the-bumblezone-forge-362479",
    "the-twilight-forest-227639",
    "theurgy-430636",
    "theurgy-kubejs-963206",
    "titanium-287342",
    // "transfer-labels-1184406", // can crash when rejoining a world: https://github.com/Buuz135/Transfer-Labels/issues/12
    "travelers-backpack-321117",
    "uranus-1010827",
    "volumetrics-1240222",
    "wds-selling-bin-1483881",
    "xaeros-minimap-263420",
    "xaeros-world-map-317780",
    "xycraft-653786",
    "yacl-667299",
)

// Mods that stay on one version, "<slug>-<project id>" to file id
val lockedMods = mapOf(
    "aaron-1384284" to "8899472", // aaron-26.1-1.20.0-build.26.jar, it has no file marked for 26.1.2
)
require(instanceMods.none { it in lockedMods }) { "In both instanceMods and lockedMods: ${instanceMods.filter { it in lockedMods }}" }

// Mods that are not on CurseForge, "<slug>" to the version id of Modrinth. Only loaded when they are in onlyMods
val modrinthMods = mapOf(
    "discord-chat-connect" to "AmP1mN8h", // 2.9.0
    // 2.2.7, only for the client
    "item-interactions-mod" to "Bqfo5woO",
)

apply(from = rootProject.file("gradle/newest-mods.gradle.kts"))
@Suppress("UNCHECKED_CAST")
val newestMods = extra["newestMods"] as (Collection<String>, String, Int) -> Map<String, String>

val instanceRuntimeOnly: Configuration = configurations.getByName("instanceRuntimeOnly") {
    extendsFrom(configurations.implementation.get(), configurations.runtimeOnly.get())
    // The instance has its own JEI
    if (devMods == "minimal") extendsFrom(localRuntime)
    // Only runs when the mods are needed, so a plain build does not ask CurseForge
    else withDependencies {
        val all = newestMods(instanceMods, minecraftVersion, 6) + lockedMods
        val unknown = onlyMods.orEmpty() - all.keys.map { it.substringBeforeLast("-") }.toSet() - modrinthMods.keys
        require(unknown.isEmpty()) { "Unknown onlyMods: $unknown" }
        all.filterKeys { onlyMods == null || it.substringBeforeLast("-") in onlyMods }.forEach { (mod, fileId) ->
            add(project.dependencies.create("curse.maven:$mod:$fileId"))
        }
        modrinthMods.filterKeys { onlyMods != null && it in onlyMods }.forEach { (mod, versionId) ->
            add(project.dependencies.create("maven.modrinth:$mod:$versionId"))
        }
    }
}

// Only published inside other mods. Copied to the "libs" folder when Gradle syncs and it is missing
val xaeroLib = "xaerolib-neoforge-26.1.2-1.1.11.jar"
if (!file("libs/$xaeroLib").isFile) {
    val outerJar = configurations.detachedConfiguration(dependencies.create("${mod("xaeros-minimap")}@jar")).singleFile
    zipTree(outerJar).matching { include("META-INF/jarjar/$xaeroLib") }.singleFile.copyTo(file("libs/$xaeroLib"))
    logger.lifecycle("Copied $xaeroLib from ${outerJar.name} to libs")
}

dependencies {
    // The heap dump analyzer of /atl find_leaks
    jarJar(project(":heapleaks"))
    implementation(project(":heapleaks"))

    val mixinSquaredCommon = "com.github.bawnorton.mixinsquared:mixinsquared-common:0.3.9"
    annotationProcessor(mixinSquaredCommon)
    compileOnly(mixinSquaredCommon)
    jarJar("com.github.bawnorton.mixinsquared:mixinsquared-neoforge:0.3.9")?.let {
        implementation(it)
    }

    // Mod versions are in gradle/mods-26.1.2.toml
    compileMods.forEach { compileOnly(it) }
    compileOnly("blank:xaerolib-neoforge:26.1.2-1.1.11") // from the "libs" folder, copied there above
    implementation(mod("ferritecore"))
    implementation(mod("modernfix"))
    implementation(mod("spark"))
    add(localRuntime.name, mod("jei"))
    add(localRuntime.name, mod("mezz-config"))
}

val generateModMetadata = tasks.register<ProcessResources>("generateModMetadata") {
    val replaceProperties = mapOf(
        "minecraft_version" to minecraftVersion,
        "minecraft_version_range" to minecraftVersionRange,
        "neo_version_range" to neoVersionRange,
        "mod_id" to modId,
        "mod_name" to modName,
        "mod_license" to modLicense,
        "mod_version" to modVersion,
    )
    inputs.properties(replaceProperties)
    expand(replaceProperties)
    from("src/main/templates")
    into(layout.buildDirectory.dir("generated/sources/modMetadata"))
}
sourceSets.named("main") {
    resources.srcDir(generateModMetadata)
}
neoForge.ideSyncTask(generateModMetadata)

tasks.register<Jar>("leaktestJar") {
    archiveBaseName = "atlleaktest"
    destinationDirectory = layout.buildDirectory.dir("leaktest")
    from(leaktestSourceSet.output)
}

publishing {
    publications {
        register<MavenPublication>("mavenJava") {
            from(components["java"])
        }
    }
    repositories {
        maven {
            url = uri("repo")
        }
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

idea {
    module.isDownloadSources = true
    module.isDownloadJavadoc = true
}
