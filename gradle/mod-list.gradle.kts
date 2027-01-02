// Reads the mods of this version from gradle/mods-<version>.toml. Used from a build script with:
//   val mod = extra["mod"] as (String) -> String
//   val compileMods = extra["compileMods"] as List<String>
// The first one returns "group:name:version" of a mod in [libraries], the second one those of the "compile" bundle.
//
// The lists are not registered as version catalogs in settings.gradle.kts on purpose. Gradle generates classes from
// catalogs that all plugins are loaded with, so a new mod in any list would remap every mod of 1.20.1 again.

val listFile = "gradle/mods-${project.name}.toml"
val lines = providers.fileContents(rootProject.layout.projectDirectory.file(listFile)).asText.get().lines()
    .map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }

val libraryLine = Regex("""([\w-]+) = \{ module = "([^":]+:[^":]+)", version = "([^"]+)" }(\s*#.*)?""")
val bundleLine = Regex(""""([\w-]+)",?(\s*#.*)?""")

val libraries = mutableMapOf<String, String>()
val bundle = mutableListOf<String>()
var section = ""
for (line in lines) {
    if (line == "[libraries]" || line == "[bundles]") {
        section = line
    } else if (section == "[libraries]") {
        val (name, module, version) = libraryLine.matchEntire(line)?.destructured
            ?: throw GradleException("Can't read this line of $listFile: $line")
        if (libraries.put(name, "$module:$version") != null) throw GradleException("$name is twice in $listFile")
    } else if (line != "compile = [" && line != "]") {
        bundle += bundleLine.matchEntire(line)?.groupValues?.get(1)
            ?: throw GradleException("Can't read this line of $listFile: $line")
    }
}

fun find(name: String): String = libraries[name] ?: throw GradleException("$name is not in [libraries] of $listFile")

extra["mod"] = ::find as (String) -> String
extra["compileMods"] = bundle.map { find(it) }
