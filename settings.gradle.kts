pluginManagement {
    repositories {
        maven("https://maven.kikugie.dev/snapshots") {
            content {
                includeGroup("dev.kikugie.stonecutter")
                includeGroup("dev.kikugie")
            }
        }
        gradlePluginPortal()
    }
}
plugins {
    id("dev.kikugie.stonecutter") version "0.11-alpha.2"
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
rootProject.name = "AllTheLeaks"
include(":heapleaks")
dependencyResolutionManagement {
    versionCatalogs {
        create("mods1201") {
            from(files("gradle/mods-1.20.1.toml"))
        }
        create("mods1211") {
            from(files("gradle/mods-1.21.1.toml"))
        }
        create("mods2612") {
            from(files("gradle/mods-26.1.2.toml"))
        }
    }
}
stonecutter {
    create(rootProject) {
        version("1.20.1").buildscript("versions/1.20.1/build.gradle.kts")
        version("1.21.1").buildscript("versions/1.21.1/build.gradle.kts")
        version("26.1.2").buildscript("versions/26.1.2/build.gradle.kts")
    }
}
