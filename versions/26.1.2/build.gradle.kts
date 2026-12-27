import com.google.gson.GsonBuilder
import com.google.gson.JsonObject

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
val modId = property("mod_id") as String
val modName = property("mod_name") as String
val modLicense = property("mod_license") as String
val modVersion = property("mod_version") as String
val modGroupId = property("mod_group_id") as String

version = modVersion
group = modGroupId

sourceSets.named("main") {
    java.srcDir(rootProject.file("src/neoforge/java"))
    resources {
        srcDir("src/generated/resources")
        exclude("src/generated/**/.cache")
    }
}

// Used by the client and server runs, so the mods of minecraftinstance.json stay out of the data and game test runs
val instanceSourceSet = sourceSets.create("instance") {
    compileClasspath += sourceSets.main.get().output
    runtimeClasspath += sourceSets.main.get().output
}

// A separate dev-only mod that plays through a test world for /atl find_leaks, see src/leaktest/README.md.
// It is not part of the released jar. Build it with :26.1.2:leaktestJar, or add -PleakTest to a client run
val leaktestSourceSet = sourceSets.create("leaktest") {
    compileClasspath += sourceSets.main.get().output
}
val leakTest = hasProperty("leakTest")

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

    maven("https://maven.bawnorton.com/releases")

    maven("https://maven.blamejared.com/") {
        // location of the maven that hosts JEI files since January 2023
        name = "Jared's maven"
    }

    flatDir {
        dir("libs")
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
            gameDirectory = file("runs/server")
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
            jvmArgument("-Xmx5000m")
            jvmArgument("-XX:+IgnoreUnrecognizedVMOptions")
            jvmArgument("-XX:+AllowEnhancedClassRedefinition")
            jvmArgument("-XX:+DisableExplicitGC")
            if (type.get().startsWith("client")) {
                programArguments.addAll("--width", "1920", "--height", "1080")
                gameDirectory = file("runs/client")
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
//   instance - the mods of minecraftinstance.json
val devMods = findProperty("devMods") as String? ?: "instance"
require(devMods in listOf("minimal", "instance")) { "Unknown devMods \"$devMods\", use minimal or instance" }

// CurseForge slugs of instance mods that are not loaded
val excludedMods = setOf(
    "security-craft", // its OldMinecartBehaviorMixin crashes with the one of Railcraft Reborn
    "transfer-labels", // can crash when rejoining a world: https://github.com/Buuz135/Transfer-Labels/issues/12
)

// CurseForge slug to dependency
val instanceMods: Map<String, String> = if (devMods != "instance") emptyMap() else {
    val mods = file("minecraftinstance.json").reader()
        .use { GsonBuilder().create().fromJson(it, JsonObject::class.java) }
        .getAsJsonArray("installedAddons")
        .map { it.asJsonObject }
        .associate { addon ->
            val projectId = addon.get("addonID").asString
            val slug = addon.get("webSiteURL").asString.split("/").last()
            val fileId = addon.getAsJsonObject("installedFile").get("id").asString
            slug to "curse.maven:$slug-$projectId:$fileId"
        }
    // A renamed slug would silently turn off its filter
    val unknown = excludedMods - mods.keys
    if (unknown.isNotEmpty()) logger.warn("Not in minecraftinstance.json, add them or update excludedMods: $unknown")
    mods - excludedMods
}

val instanceRuntimeOnly: Configuration = configurations.getByName("instanceRuntimeOnly") {
    extendsFrom(configurations.implementation.get(), configurations.runtimeOnly.get())
    // The instance has its own JEI
    if (devMods == "minimal") extendsFrom(localRuntime)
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
    compileOnly(mods2612.bundles.compile)
    implementation(mods2612.ferritecore)
    implementation(mods2612.modernfix)
    implementation(mods2612.spark)
    add(localRuntime.name, mods2612.jei)
    add(localRuntime.name, mods2612.mezz.config)

    // Mods loaded by the client and server runs, see devMods above
    instanceMods.values.forEach { add(instanceRuntimeOnly.name, it) }
}

val generateModMetadata = tasks.register<ProcessResources>("generateModMetadata") {
    val replaceProperties = mapOf(
        "minecraft_version" to minecraftVersion,
        "minecraft_version_range" to minecraftVersionRange,
        "neo_version" to neoVersion,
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
