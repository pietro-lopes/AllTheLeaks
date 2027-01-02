<img src="src/main/resources/icon.png" width=100>

# AllTheLeaks

## 📰 Introduction
This mod is designed to fix various memory leaks from mods, Minecraft and (Neo)Forge.

Many players suffer from playing their modded modpacks and eventually needing to close the game or crash after some time.
This is a classic symptom of memory leak.

Our goal is to make it as much stable as possible.

## 🗳️ Motivation
To fill the gap between the fast pace of some modpack development and mod fixes, specially for deprecated Minecraft versions.
When the original mod implement their fixes, we disable ours.

## 📦 Installation

Mod is available on [CurseForge](https://www.curseforge.com/minecraft/mc-mods/alltheleaks).

| Minecraft | Loader | Changes | Leaks that are still open in the mods |
| --- | --- | --- | --- |
| 1.20.1 | Forge | [Changelog](versions/1.20.1/CHANGELOG.md) | [Open issues](versions/1.20.1/OPEN_ISSUES.md) |
| 1.21.1 | NeoForge | [Changelog](versions/1.21.1/CHANGELOG.md) | [Open issues](versions/1.21.1/OPEN_ISSUES.md) |
| 26.1.2 | NeoForge | [Changelog](versions/26.1.2/CHANGELOG.md) | [Open issues](versions/26.1.2/OPEN_ISSUES.md) |

## 🔧 Usage

After installation, the mod will automatically apply the memory fixes that are needed.

To find out what is still leaking, use these commands in game:

- `/atl force_refresh` updates the count of the leaked objects.
- `/atl find_leaks` takes a heap dump and makes a report of what is holding the leaked objects. The game freezes
  while it does that.
- `/atl upload_report` uploads a report, so that you can share its link.

## 🤔 FAQ
- *Will it increase my FPS?*<br>
  If you have plenty of memory, probably not.<br>
  But will certainly help stability, and for people with mid to low memory it will help a ton.<br>
  *Stability, meaning it will be as smooth as you just logged in through your entire gaming session.*
- *Does it run on server?*<br>
  Yes. There are some fixes that are common for server and clients.<br>
- *I am using this mod, but I am still having instability over time!*<br>
  Use `/atl find_leaks` after playing for a while, and [open an issue](https://github.com/pietro-lopes/AllTheLeaks/issues) with the link of the report.
- *Will you fix every mod?*<br>
  No, a few are left to their own developers. See [Mods that won't get a fix](WONT_FIX.md).

## 🤝 Contributing

The easiest way to help is to share a report of `/atl find_leaks`. To work on the code, see [Development](#-development).

## 💻 Development

Open this directory as a Gradle project. The wrapper runs Stonecutter 0.11-alpha.2
on JDK 25. Install JDKs 17, 21 and 25 for the three compilation targets.
On Windows use `gradlew.bat` in place of `./gradlew`.

| Minecraft | Loader | JDK | Build | Build script |
| --- | --- | --- | --- | --- |
| 1.20.1 | Forge 47.4.32 | 17 | `./gradlew :1.20.1:build` | `versions/1.20.1/build.gradle.kts` |
| 1.21.1 | NeoForge 21.1.265 | 21 | `./gradlew :1.21.1:build` | `versions/1.21.1/build.gradle.kts` |
| 26.1.2 | NeoForge 26.1.2.130 | 25 | `./gradlew :26.1.2:build` | `versions/26.1.2/build.gradle.kts` |

Run `./gradlew build` for all targets. Find each mod in
`versions/<version>/build/libs/`.

### Publishing

Describe changes under `## [Unreleased]` in `versions/<version>/CHANGELOG.md`.
Then run the "Publish to CurseForge" workflow on GitHub and pick which part of
the mod version to raise: major, minor or patch. It updates `gradle.properties`,
moves the unreleased changes under the new version, commits that and publishes.

- A dry run commits and publishes nothing. Its summary shows the changelog and a
  diff of what would be committed, the jar with the new version is in its artifacts.
- `none` publishes the current version again, for when the release was committed
  but the upload to CurseForge failed.

### Fixes shown in reports

The viewer of the `/atl find_leaks` reports shows which suspects have a fix. It
reads `versions/<version>/fixes.json` from GitHub. The `jar` task updates that
file from the `@Issue` classes and their mixins, commit it together with the fix.

- A version of `null` means that the fix comes with the next release. The publish
  workflow fills it in.
- Fields are found in the description (`` `Class#field` ``) and in the code that
  sets or clears them. Add others with `suspects = "com.example.Class#field"`,
  for example when a mixin only prevents the leak. `build/fixes-unmatched.txt` of
  each version lists the fixes without a field. What a lambda captured is named like
  in the reports, `com.example.Class$$Lambda#arg$1`.
- When a fix releases fields of other mods too, set `through` to a mod id or a
  class that is always in the trace. Without it only fields of `modId` match.
- When a fix gets better for a field that it already had, set the version of that
  field to `null` by hand.
- A `suspects` field added to a fix that is already released starts with `null`,
  set the version that has the fix by hand.

### Editing sources

Run `./gradlew "Set active project to 1.21.1"` before editing the 1.21.1
variant. Substitute either other version to switch again. Refresh Gradle
in the IDE after switching. Switching rewrites the conditional comments
in shared files. Building an individual target works independently of the
active version.

- `src/main/` contains common code and [Stonecutter conditions](https://stonecutter.kikugie.dev/wiki/v2/guides/start/comment-overview).
  Use `forge` and `neoforge` for differences between the loaders, like `//? if forge {`, and versions for the rest.
- `src/neoforge/java/` contains code shared by both NeoForge versions, also with conditions.
- `src/leaktest/java/` contains the leak test driver, also with conditions. Its mixins, resources and README are in
  `versions/<version>/src/leaktest/`.
- `versions/<version>/src/main/` contains the remaining loader or version
  code, mixin configuration and metadata.

Put each class in only one source directory per target. Keep version
properties and build scripts in each target's version directory.
The older targets use local dependencies in their respective `libs/`
directories. Keep those files available when moving the workspace.
Check third-party distribution terms before publishing local libraries.

### Proof that it exists

Everything that the `leaks` package uses of another mod (classes, methods and fields) must be looked up with
`ReflectionHelper` in the static block of the issue, also when it is called directly. When a mod renames something, only
that issue is skipped and the game doesn't crash. `./gradlew :<version>:checkLeakIntegrity` checks it, and the jar is not
built without it. `CLAUDE.md` has the details.

### Dev runs

The dev runs load the newest CurseForge version of the mods in `instanceMods`, and
the pinned version of the ones in `lockedMods`, both in the build script of each version.
This needs a key from https://console.curseforge.com, set as `curseForgeApiKey=<key>`
in the `gradle.properties` of your user folder (`~/.gradle/`), never in this repository.
Add `-PdevMods=minimal` to run without those mods and without a key. On 1.20.1 and 1.21.1, `-PonlyMods=jei` loads
only the mods with these slugs, for a quick test. List the mods they need too.

## 📝 License

This project is licensed under the MIT License - see the [LICENSE.txt](LICENSE.txt) file for details.

## 📬 Contact

You can reach me on [All The Mods Discord](https://discord.gg/allthemods) with `@Uncandango`, you can also open your issue here or comment on the mod comment's section on CurseForge.

## 👍 Sponsors
<img src="https://www.yourkit.com/images/yklogo.png" width=100>
YourKit supports open source projects with innovative and intelligent tools
for monitoring and profiling Java and .NET applications.
YourKit is the creator of <a href="https://www.yourkit.com/java/profiler/">YourKit Java Profiler</a>,
<a href="https://www.yourkit.com/dotnet-profiler/">YourKit .NET Profiler</a>,
and <a href="https://www.yourkit.com/youmonitor/">YourKit YouMonitor</a>.
