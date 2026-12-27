import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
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

    maven { url = uri("https://maven.bawnorton.com/releases") }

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
    group = modGroupId
    version = modVersion
}

apply(from = rootProject.file("gradle/open-issues.gradle.kts"))

java.toolchain.languageVersion = JavaLanguageVersion.of(21)

sourceSets.named("main") {
    java.srcDir(rootProject.file("src/legacy/java"))
    resources.srcDir(rootProject.file("src/legacy/resources"))
    java.srcDir(rootProject.file("src/neoforge/java"))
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
            gameDirectory = file("runs/server")
            sourceSet = sourceSets.getByName("jeiServer")
        }
        register("server-emi") {
            server()
            gameDirectory = file("runs/server")
            sourceSet = sourceSets.getByName("emiServer")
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
//   instance - the mods of minecraftinstance.json
val devMods = findProperty("devMods") as String? ?: "instance"
require(devMods in listOf("minimal", "instance")) { "Unknown devMods \"$devMods\", use minimal or instance" }

// CurseForge slugs of instance mods that are not loaded
val excludedMods = setOf(
    "accessories",
    "accessories-cc-layer", // Has its own Curios
    "accessories-compat-layer",
    "corail-tombstone",
)

// CurseForge slugs of instance mods that are only loaded by some of the runs, the others are loaded by all of them
val runOnlyMods = mapOf(
    "just-enough-professions-jep" to listOf(jeiRuntimeOnly),
    "ftb-jei-extras" to listOf(jeiRuntimeOnly),
    "emi" to listOf(emiRuntimeOnly, emiServerRuntimeOnly),
    "emi-loot" to listOf(emiRuntimeOnly, emiServerRuntimeOnly),
    "entity-model-features" to listOf(jeiRuntimeOnly, emiRuntimeOnly),
    "entity-texture-features-fabric" to listOf(jeiRuntimeOnly, emiRuntimeOnly),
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
    val unknown = excludedMods + runOnlyMods.keys - mods.keys
    if (unknown.isNotEmpty()) logger.warn("Not in minecraftinstance.json, add them or update excludedMods or runOnlyMods: $unknown")
    mods - excludedMods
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
).forEach { (jar, mod) ->
    copyToLibs(jar) { configurations.detachedConfiguration(dependencies.create("$mod@jar")).singleFile }
}
// This one is inside the Ender IO jar copied above
copyToLibs("com.enderio.endercore-8.0.4-alpha.jar") { file("libs/com.enderio.enderio-base-8.0.4-alpha.jar") }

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
    compileOnly(mods1211.bundles.compile)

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

    // Mods loaded by the dev runs, see devMods above
    instanceMods.forEach { (slug, mod) ->
        val configurations = runOnlyMods[slug] ?: listOf(configurations.runtimeOnly.get())
        configurations.forEach { add(it.name, mod) }
    }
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

