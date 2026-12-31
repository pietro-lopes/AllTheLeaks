package dev.uncandango.alltheleaks.feature.client.mods.jei;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.Trackable;
import mezz.jei.api.runtime.IJeiRuntime;

import java.lang.ref.WeakReference;

/**
 * The runtime holds all recipes and ingredients of JEI. It counts as leaked from when JEI stops, and so do its two biggest
 * parts, because mods can also hold only those
 */
@Issue(modId = "jei", issueId = "Track JEI Runtime", versionRange = "*", mixins = {
        "main.JeiRuntimeMixin", "main.JeiRecipeManagerMixin", "main.JeiIngredientManagerMixin" }, description = "Also finds the JEI runtimes, recipe managers and ingredient managers that are still held after JEI has stopped")
public class TrackRuntime {
    private static WeakReference<IJeiRuntime> current = new WeakReference<>(null);

    public static void onAvailable(IJeiRuntime runtime) {
        current = new WeakReference<>(runtime);
    }

    public static void onUnavailable() {
        var runtime = current.get();
        if (runtime != null) {
            Trackable.startTracking(runtime);
            Trackable.startTracking(runtime.getRecipeManager());
            Trackable.startTracking(runtime.getIngredientManager());
        }
        current = new WeakReference<>(null);
    }
}
