package dev.uncandango.alltheleaks.feature.client.mods.minecraft;

import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.annotation.Issue;

/** Every reload loads all resources again, so the game takes much longer to start */
@Issue(modId = "minecraft", issueId = "Warn Startup Reload", versionRange = "[1.20.1,)", mixins = {
        "main.MinecraftReloadMixin" }, description = "Logs a warning with the stack trace when the resources are loaded again while the game starts")
public class WarnStartupReload {
    // Some mods wait for the title screen. Later it is most likely the player who changes the resource packs
    private static final long AFTER_LOADING = 10_000;

    private static long loadedAt = -1;
    // Minecraft or its task queue runs a reload later that already has a warning
    private static boolean delayed;

    public static void onLoaded() {
        if (loadedAt == -1)
            loadedAt = System.currentTimeMillis();
    }

    public static void onDelayed() {
        if (isStarting()) {
            warn();
            delayed = true;
        }
    }

    public static void onReload(boolean waitsForOther) {
        if (!isStarting() && !delayed)
            return;
        if (delayed) {
            // Still has to wait for the current one, so it comes back once more
            delayed = waitsForOther;
            return;
        }
        warn();
        delayed = waitsForOther;
    }

    public static void onError(Throwable error) {
        if (isStarting())
            AllTheLeaks.LOGGER.warn(
                    "Loading the resources failed while the game starts, so all of them are loaded again. This makes the start slower, caused by:",
                    error);
    }

    private static boolean isStarting() {
        return loadedAt == -1 || System.currentTimeMillis() - loadedAt < AFTER_LOADING;
    }

    private static void warn() {
        AllTheLeaks.LOGGER.warn(
                "A mod loads all resources again while the game starts. This makes the start slower, report it to the mod in this stack trace:",
                new Throwable("Resource reload during startup"));
    }
}
