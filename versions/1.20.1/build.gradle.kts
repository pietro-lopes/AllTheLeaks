import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import org.gradle.jvm.tasks.Jar
import net.neoforged.moddevgradle.legacyforge.tasks.RemapJar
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

    maven { url = uri("https://maven.bawnorton.com/releases") }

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

java.toolchain.languageVersion = JavaLanguageVersion.of(17)

sourceSets.named("main") {
    java.srcDir(rootProject.file("src/legacy/java"))
    resources.srcDir(rootProject.file("src/legacy/resources"))
}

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

// A separate dev-only mod that plays through a test world for /atl find_leaks, see src/leaktest/README.md.
// It is not part of the released jar. Build it with :1.20.1:reobfLeaktestJar, or add -PleakTest to a client run
val leaktestSourceSet = sourceSets.create("leaktest") {
    compileClasspath += sourceSets.main.get().output
}
val leakTest = hasProperty("leakTest")

val mc = minecraftVersion
val fg = forgeVersion
legacyForge {
    version = "$mc-$fg"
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
            gameDirectory = file("runs/server")
            jvmArgument("-Dproduction")
        }

        configureEach {
            //logLevel = org.slf4j.event.Level.DEBUG
            systemProperty("forge.logging.console.level", "debug")
            systemProperty("forge.logging.markers", "LOADING")
            //loggingConfigFile
            jvmArgument("-XX:+DisableExplicitGC") // Test gc command
            jvmArgument("-Xmx5000m")
            // AllowEnhancedClassRedefinition only exists on the JetBrains Runtime
            jvmArgument("-XX:+IgnoreUnrecognizedVMOptions")
            jvmArgument("-XX:+AllowEnhancedClassRedefinition")
            jvmArgument("-Dgeckolib.disable_examples=true")
            if (type.get().startsWith("client")) {
                programArguments.addAll("--width", "1920", "--height", "1080")
                gameDirectory = file("runs/client")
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
//   instance - the mods of minecraftinstance.json
val devMods = findProperty("devMods") as String? ?: "instance"
require(devMods in listOf("minimal", "instance")) { "Unknown devMods \"$devMods\", use minimal or instance" }

// CurseForge slugs of instance mods that are not loaded:
//   tfc-volcanoes     - its @Overwrite mixins break the run
//   mana-and-artifice - makes the logs WARN only
//   terrafirmacraft   - crashes with serene-seasons, both redirect the same call in Biome
val excludedMods = setOf("tfc-volcanoes", "mana-and-artifice", "terrafirmacraft")

// CurseForge slugs of instance mods that are only loaded by the client runs, they crash the server
val clientOnlyMods = setOf("perception", "entity-model-features", "entity-texture-features-fabric")

// CurseForge slugs of Immersive Vehicles packs, the mod only finds them in the "mods" folder of the run
val vehiclePacks = setOf("transport-simulator-official-vehicle-set")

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
    val unknown = excludedMods + clientOnlyMods + vehiclePacks - mods.keys
    require(unknown.isEmpty()) { "Not in minecraftinstance.json, update excludedMods, clientOnlyMods or vehiclePacks: $unknown" }
    mods - excludedMods
}

// Jars that are only published inside another mod. Missing ones are copied to the "libs" folder when Gradle syncs
mapOf(
    "flywheel-forge-1.20-0.6.9-4.jar" to mods1201.create.asProvider(),
    "mclib-20.jar" to mods1201.geckolib,
    "fabric-networking-api-v1-1.3.11+503a202477.jar" to mods1201.forgified.fabric.api,
).filterKeys { !file("libs/$it").isFile }.forEach { (jar, mod) ->
    val outerJar = configurations.detachedConfiguration(dependencies.create("${mod.get()}@jar")).singleFile
    zipTree(outerJar).matching { include("META-INF/jarjar/$jar") }.singleFile.copyTo(file("libs/$jar"))
    logger.lifecycle("Copied $jar from ${outerJar.name} to libs")
}

val vehiclePackJars = configurations.detachedConfiguration(
    *instanceMods.filterKeys { it in vehiclePacks }.values.map { dependencies.create("$it@jar") }.toTypedArray()
)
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

    jarJar("blank:gcpath-api:0.1.0-SNAPSHOT")?.let {
        implementation(it)
    }

    jarJar("blank:gcpath-capture:0.1.0-SNAPSHOT")?.let {
        implementation(it)
    }

    jarJar("blank:gcpath-protocol:0.1.0-SNAPSHOT")?.let {
        implementation(it)
    }

    "leaktestAnnotationProcessor"("org.spongepowered:mixin:0.8.5:processor")
    "leaktestAnnotationProcessor"("io.github.llamalad7:mixinextras-common:0.5.0")
    "leaktestCompileOnly"("io.github.llamalad7:mixinextras-common:0.5.0")

    // Mod versions are in gradle/mods-1.20.1.toml
    modCompileOnly(mods1201.bundles.compile)
    compileOnly(mods1201.modernfix)

    // Jars from the "libs" folder, copied there above
    modCompileOnly("blank:flywheel-forge-1.20:0.6.9-4") // flywheel-forge-1.20.1-0.6.9-4.jar
    modCompileOnly("blank:fabric-networking-api-v1:1.3.11+503a202477")

    // Mods loaded by the dev runs, see devMods above
    (instanceMods - vehiclePacks).forEach { (slug, mod) ->
        if (slug in clientOnlyMods) modClientRuntimeOnly(mod) else modRuntimeOnly(mod)
    }
}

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
    mustRunAfter(tasks.compileJava, tasks.named("compileLeaktestJava"))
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
