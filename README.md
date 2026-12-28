# All The Leaks

Open this directory as a Gradle project. The wrapper runs Stonecutter 0.11-alpha.2
on JDK 25. Install JDKs 17, 21 and 25 for the three compilation targets.
On Windows use `gradlew.bat` in place of `./gradlew`.

| Minecraft | Loader | JDK | Build | Build script |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge 47.4.10 | 17 | `./gradlew :1.20.1:build` | `versions/1.20.1/build.gradle.kts` |
| 1.21.1 | NeoForge 21.1.228 | 21 | `./gradlew :1.21.1:build` | `versions/1.21.1/build.gradle.kts` |
| 26.1.2 | NeoForge 26.1.2.130 | 25 | `./gradlew :26.1.2:build` | `versions/26.1.2/build.gradle.kts` |

Run `./gradlew build` for all targets. Find each mod in
`versions/<version>/build/libs/`.

## Publishing

Raise the mod version in `versions/<version>/gradle.properties` and describe it in
`versions/<version>/CHANGELOG.md` under a heading like `## 2.0.0`. Then run the
"Publish to CurseForge" workflow on GitHub, it fails when that heading is missing.

## Editing sources

Run `./gradlew "Set active project to 1.21.1"` before editing the 1.21.1
variant. Substitute either other version to switch again. Refresh Gradle
in the IDE after switching. Switching rewrites the conditional comments
in shared files. Building an individual target works independently of the
active version.

- `src/main/` contains common code and [Stonecutter conditions](https://stonecutter.kikugie.dev/wiki/v2/guides/start/comment-overview).
- `src/legacy/` contains Java and resources used by 1.20.1 and 1.21.1.
- `src/neoforge/java/` contains code shared by both NeoForge versions.
- `versions/<version>/src/main/` contains the remaining loader or version
  code, mixin configuration and metadata. The 1.20.1 `refactor/` directory
  remains outside the Java source set, as in the original project.

Put each class in only one source directory per target. Keep version
properties and build scripts in each target's version directory.
The older targets use local dependencies in their respective `libs/`
directories. Keep those files available when moving the workspace.
Check third-party distribution terms before publishing local libraries.

## Dev runs

The dev runs load the newest CurseForge version of the mods in `instanceMods`, and
the pinned version of the ones in `lockedMods`, both in the build script of each version.
This needs a key from https://console.curseforge.com, set as `curseForgeApiKey=<key>`
in the `gradle.properties` of your user folder (`~/.gradle/`), never in this repository.
Add `-PdevMods=minimal` to run without those mods and without a key.
