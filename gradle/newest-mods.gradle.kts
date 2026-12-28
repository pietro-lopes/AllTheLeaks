import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import java.io.IOException
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.util.Properties

// Finds the newest CurseForge file of each mod (release, beta or alpha), for the dev runs. Used from a build script with:
//   val newestMods = extra["newestMods"] as (Collection<String>, String, Int) -> Map<String, String>
// It takes "<slug>-<project id>" names, the Minecraft version and the mod loader (1 Forge, 6 NeoForge),
// and returns the file id of each name. All mods are asked for in a single request.
//
// The CurseForge API needs a key from https://console.curseforge.com, set it as curseForgeApiKey in
// ~/.gradle/gradle.properties and never in a file of this repository. The runs that load these mods fail without it.
//
// The result is saved in .gradle/newest-mods, and used again with --offline or when the request fails.

// A value source, so Gradle asks again on every run instead of keeping the versions in the configuration cache
abstract class NewestMods : ValueSource<Map<String, String>, NewestMods.Parameters> {
    interface Parameters : ValueSourceParameters {
        val mods: ListProperty<String>
        val minecraft: Property<String>
        val loader: Property<Int>
        val apiKey: Property<String>
        val offline: Property<Boolean>
        val savedFile: RegularFileProperty
    }

    private class ModFile(val id: String, val name: String)

    override fun obtain(): Map<String, String> {
        val logger = Logging.getLogger("newestMods")
        val mods = parameters.mods.get()
        val savedFile = parameters.savedFile.get().asFile
        val properties = Properties().apply { if (savedFile.exists()) savedFile.reader().use { load(it) } }
        val saved = mods.filter { it in properties.stringPropertyNames() }.associateWith { properties.getProperty(it) }
        if (parameters.offline.get()) return saved

        val files = try {
            request(mods.map { projectId(it) })
        } catch (e: IOException) {
            logger.warn("Could not ask CurseForge for the newest mods, using the saved versions: $e")
            return saved
        }
        val newest = mods.mapNotNull { mod -> files[projectId(mod)]?.let { mod to it } }.toMap()
        newest.forEach { (mod, file) ->
            val old = saved[mod]
            if (old != null && old != file.id) logger.lifecycle("Updated $mod from $old to ${file.id} (${file.name})")
        }
        savedFile.parentFile.mkdirs()
        savedFile.writeText(newest.toSortedMap().map { (mod, file) -> "$mod=${file.id}\n" }.joinToString(""))
        return newest.mapValues { it.value.id }
    }

    private fun projectId(mod: String) = mod.substringAfterLast("-").toLong()

    private fun request(projectIds: List<Long>): Map<Long, ModFile> {
        val url = "https://api.curseforge.com/v1/mods"
        val request = HttpRequest.newBuilder(URI(url))
            .timeout(Duration.ofSeconds(60))
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
            .header("x-api-key", parameters.apiKey.get())
            .POST(HttpRequest.BodyPublishers.ofString(JsonOutput.toJson(mapOf("modIds" to projectIds))))
            .build()
        val response = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build()
            .send(request, HttpResponse.BodyHandlers.ofString())
        if (response.statusCode() != 200) throw IOException("$url answered ${response.statusCode()}")

        val data = (JsonSlurper().parseText(response.body()) as Map<*, *>)["data"] as List<*>
        return data.map { it as Map<*, *> }.mapNotNull { mod ->
            val newest = (mod["latestFilesIndexes"] as List<*>).map { it as Map<*, *> }
                .filter { it["gameVersion"] == parameters.minecraft.get() }
                // Old files can have no loader
                .filter { it["modLoader"] == null || (it["modLoader"] as Number).toInt() == parameters.loader.get() }
                .maxByOrNull { (it["fileId"] as Number).toLong() } ?: return@mapNotNull null
            (mod["id"] as Number).toLong() to ModFile(newest["fileId"].toString(), newest["filename"].toString())
        }.toMap()
    }
}

fun findNewest(mods: Collection<String>, minecraft: String, loader: Int): Map<String, String> {
    val key = providers.gradleProperty("curseForgeApiKey").orNull
    if (key.isNullOrBlank()) {
        val userProperties = gradle.gradleUserHomeDir.resolve("gradle.properties")
        throw GradleException(
            "The CurseForge API key is not set, it is needed to find the mods of this run. Either:\n" +
                "  - get a key from https://console.curseforge.com and add curseForgeApiKey=<key> to $userProperties\n" +
                "  - run with -PdevMods=minimal, which only loads a few mods and needs no key"
        )
    }
    val versions = providers.of(NewestMods::class.java) {
        parameters.mods.set(mods)
        parameters.minecraft.set(minecraft)
        parameters.loader.set(loader)
        parameters.apiKey.set(key)
        parameters.offline.set(gradle.startParameter.isOffline)
        parameters.savedFile.set(rootProject.file(".gradle/newest-mods/${project.name}.properties"))
    }.get()
    val missing = mods - versions.keys
    if (missing.isNotEmpty()) {
        throw GradleException("No file for $minecraft was found on CurseForge (or saved, when it can't be asked). Lock or remove: $missing")
    }
    return versions
}

extra["newestMods"] = ::findNewest as (Collection<String>, String, Int) -> Map<String, String>
