package dev.uncandango.alltheleaks.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.uncandango.alltheleaks.AllTheLeaks;
import net.minecraft.util.GsonHelper;
//? if forge {
/*import net.minecraftforge.fml.loading.FMLPaths;
*///?} else {
import net.neoforged.fml.loading.FMLPaths;
//?}

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ATLProperties {
    private static final Gson GSON = new GsonBuilder().setLenient().setPrettyPrinting().disableHtmlEscaping()
            .serializeNulls().create();
    private static final Path path = FMLPaths.CONFIGDIR.get().resolve("alltheleaks.json");
    private static final JsonObject defaultProperties = getDefaultProperties();
    private static final Set<String> WITHOUT_RESTART = Set.of("verbose", "showSummaryOnDebugScreen", "mainMenuButton");
    private static ATLProperties INSTANCE;
    private static JsonObject properties;
    //? if <=1.20.1 {
    /*public boolean preventSearchIgnoredItems;
    public boolean resourceLocationDedupe;
    *///?}
    //? if <=1.21.1 {
    /*public boolean ingredientDedupe;
    *///?}
    //? if 1.21.1 {
    /*public boolean disableSearchTree;
    public boolean disableEternalStarlightProgress;
    public boolean skipTickingUnloadedFluxNetworks;
    *///?}
    //? if >1.20.1 {
    public int version;
    public boolean debugChunkLoading;
    //?}
    /** Clears what other mods keep of a JEI that has stopped, also turns on the fixes of single mods for that */
    public boolean clearJeiPluginFields;
    public boolean debugNativeImage;
    public int logIntervalInMinutes;
    public boolean showSummaryOnDebugScreen;
    public int memoryUsageWarningPercentage;
    public boolean debugThreadsStuck;
    public Set<String> skipMods = new HashSet<>();
    /** Only leaves the tracking on, to compare the game with and without the fixes */
    public boolean disableAllFixes;
    public boolean verbose;
    /** Opens the screen of this mod, which is also behind the button Config in the list of mods */
    public boolean mainMenuButton;
    /** Where find_leaks writes its heap dumps, next to the reports when it is empty */
    public String heapDumpDirectory = "";

    private ATLProperties() {
        load();
    }

    public static void save() {
        if (properties == null) {
            properties = defaultProperties.deepCopy();
        }
        try (var writer = Files.newBufferedWriter(path)) {
            defaultProperties.asMap().forEach((key, val) -> {
                properties.asMap().putIfAbsent(key, val);
            });
            GSON.toJson(properties, writer);
        } catch (IOException e) {
            AllTheLeaks.LOGGER.error("Failed to save config file", e);
        }
    }

    public static ATLProperties get() {
        if (INSTANCE == null) {
            INSTANCE = new ATLProperties();
        }
        return INSTANCE;
    }

    /** The options that are on or off */
    public static List<String> switches() {
        return defaultProperties.entrySet().stream()
                .filter(entry -> entry.getValue().isJsonPrimitive() && entry.getValue().getAsJsonPrimitive().isBoolean())
                .map(Map.Entry::getKey).toList();
    }

    public static boolean isOn(String option) {
        get();
        return GsonHelper.getAsBoolean(properties, option, false);
    }

    /** Most of them decide which mixins and fixes are loaded */
    public static boolean needsRestart(String option) {
        return !WITHOUT_RESTART.contains(option);
    }

    /** Saves it. An option that needs a restart keeps its old value in this session */
    public static void set(String option, boolean value) {
        var config = get();
        properties.addProperty(option, value);
        switch (option) {
            case "verbose" -> config.verbose = value;
            case "showSummaryOnDebugScreen" -> config.showSummaryOnDebugScreen = value;
            case "mainMenuButton" -> config.mainMenuButton = value;
            default -> {
            }
        }
        save();
    }

    private static JsonObject getDefaultProperties() {
        var properties = new JsonObject();
        //? if <=1.20.1 {
        /*properties.addProperty("preventSearchIgnoredItems", false);
        properties.addProperty("resourceLocationDedupe", false);
        *///?}
        //? if <=1.21.1 {
        /*properties.addProperty("ingredientDedupe", false);
        *///?}
        //? if 1.21.1 {
        /*properties.addProperty("disableSearchTree", false);
        properties.addProperty("disableEternalStarlightProgress", false);
        properties.addProperty("skipTickingUnloadedFluxNetworks", false);
        *///?}
        //? if >1.20.1 {
        properties.addProperty("version", 1);
        properties.addProperty("debugChunkLoading", false);
        //?}
        properties.addProperty("clearJeiPluginFields", false);
        properties.addProperty("debugNativeImage", false);
        properties.addProperty("logIntervalInMinutes", 10);
        properties.addProperty("showSummaryOnDebugScreen", true);
        properties.addProperty("memoryUsageWarningPercentage", 90);
        properties.addProperty("debugThreadsStuck", false);
        properties.add("skipMods", new JsonArray());
        properties.addProperty("disableAllFixes", false);
        properties.addProperty("verbose", false);
        properties.addProperty("mainMenuButton", false);
        properties.addProperty("heapDumpDirectory", "");
        return properties;
    }

    public void load() {
        if (!path.toFile().exists()) {
            save();
        }
        try (var reader = Files.newBufferedReader(path)) {
            properties = GSON.fromJson(reader, JsonObject.class);
            //? if >1.20.1 {
            this.version = GsonHelper.getAsInt(properties, "version", 0);
            this.debugChunkLoading = GsonHelper.getAsBoolean(properties, "debugChunkLoading", false);
            //?}
            //? if <=1.20.1 {
            /*this.preventSearchIgnoredItems = GsonHelper.getAsBoolean(properties, "preventSearchIgnoredItems", false);
            this.resourceLocationDedupe = GsonHelper.getAsBoolean(properties, "resourceLocationDedupe", false);
            this.ingredientDedupe = GsonHelper.getAsBoolean(properties, "ingredientDedupe", false);
            *///?}
            //? if 1.21.1 {
            /*// Version 0 forces it to false because at some point we shipped it as true
            this.ingredientDedupe = this.version != 0
                    && GsonHelper.getAsBoolean(properties, "ingredientDedupe", false);
            this.disableSearchTree = GsonHelper.getAsBoolean(properties, "disableSearchTree", false);
            this.disableEternalStarlightProgress = GsonHelper.getAsBoolean(properties,
                    "disableEternalStarlightProgress", false);
            this.skipTickingUnloadedFluxNetworks = GsonHelper.getAsBoolean(properties,
                    "skipTickingUnloadedFluxNetworks", false);
            *///?}
            this.clearJeiPluginFields = GsonHelper.getAsBoolean(properties, "clearJeiPluginFields", false);
            this.debugNativeImage = GsonHelper.getAsBoolean(properties, "debugNativeImage", false);
            this.logIntervalInMinutes = GsonHelper.getAsInt(properties, "logIntervalInMinutes", 10);
            this.showSummaryOnDebugScreen = GsonHelper.getAsBoolean(properties, "showSummaryOnDebugScreen", true);
            this.memoryUsageWarningPercentage = GsonHelper.getAsInt(properties, "memoryUsageWarningPercentage", 90);
            this.debugThreadsStuck = GsonHelper.getAsBoolean(properties, "debugThreadsStuck", false);
            for (var mod : GsonHelper.getAsJsonArray(properties, "skipMods", new JsonArray())) {
                if (mod.isJsonPrimitive()) {
                    this.skipMods.add(mod.getAsString());
                }
            }
            this.disableAllFixes = GsonHelper.getAsBoolean(properties, "disableAllFixes", false);
            this.verbose = GsonHelper.getAsBoolean(properties, "verbose", false);
            this.mainMenuButton = GsonHelper.getAsBoolean(properties, "mainMenuButton", false);
            this.heapDumpDirectory = GsonHelper.getAsString(properties, "heapDumpDirectory", "");
        } catch (Throwable e) {
            AllTheLeaks.LOGGER.error("Failed to load config file", e);
        } finally {
            save();
        }
    }

}
