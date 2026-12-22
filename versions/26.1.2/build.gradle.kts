plugins {
    id("dev.kikugie.stonecutter")
    id("java-library")
    id("maven-publish")
    id("net.neoforged.moddev")
    idea
    id("com.diffplug.spotless") version "6.25.0"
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
        indentWithSpaces()
        toggleOffOn()
        eclipse().configFile(rootProject.file("codeformat/codeformat.xml"))
        custom("noWildcardImports", {
            if (it.contains("*;\n")) {
                throw Error("No Wildcard import allowed!")
            }
            it
        })
        bumpThisNumberIfACustomStepChanges(1)
    }
}

base {
    archivesName = modId
}

java.toolchain.languageVersion = JavaLanguageVersion.of(25)

neoForge {
    version = neoVersion

    runs {
        register("client") {
            client()
            systemProperty("neoforge.enabledGameTestNamespaces", modId)
        }

        register("server") {
            server()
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
    }
}

val localRuntime = configurations.create("localRuntime")
configurations.runtimeClasspath {
    extendsFrom(localRuntime)
}

dependencies {
    val mixinSquaredCommon = "com.github.bawnorton.mixinsquared:mixinsquared-common:0.3.9"
    annotationProcessor(mixinSquaredCommon)
    compileOnly(mixinSquaredCommon)
    jarJar("com.github.bawnorton.mixinsquared:mixinsquared-neoforge:0.3.9")?.let {
        implementation(it)
    }

    compileOnly("mezz.jei:jei-26.1.2-neoforge:29.54.0.123")
    add(localRuntime.name, "mezz.jei:jei-26.1.2-neoforge:29.54.0.123")

    implementation("curse.maven:ferritecore-429235:7806039")
    implementation("curse.maven:modernfix-790626:9467433")
    implementation("curse.maven:spark-361579:10143618")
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
