plugins {
    // All versions share the ModDevGradle classes that register IDEA Ext on the root project.
    id("net.neoforged.moddev") version "2.0.150" apply false
    id("net.neoforged.moddev.legacyforge") version "2.0.150" apply false
}

stonecutter active "1.21.1"
