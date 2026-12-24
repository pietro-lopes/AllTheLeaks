// The heap dump analyzer of /atl find_leaks. It is nested in the mod jar of every version and runs in its own process,
// so it only uses the JDK. It also works by itself: java -jar heapleaks-<version>.jar
plugins {
    `java-library`
}

group = "dev.uncandango.heapleaks"
// Raise it with every change, the loader picks the newest one when there is more than one
version = "1.1.0"

// The oldest Java of the targets
java.toolchain.languageVersion = JavaLanguageVersion.of(17)

tasks.compileJava {
    options.encoding = "UTF-8"
}

tasks.jar {
    manifest.attributes(
        "Main-Class" to "dev.uncandango.heapleaks.HeapLeaks",
        "Automatic-Module-Name" to "dev.uncandango.heapleaks",
        // Lets the loaders find it in the dev runs too
        "FMLModType" to "GAMELIBRARY",
        "Implementation-Version" to project.version,
    )
}
