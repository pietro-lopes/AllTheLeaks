package dev.uncandango.alltheleaks.leaks.common.mods.kubejs;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.ReloadableServerResources;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;

import java.lang.invoke.VarHandle;

@Issue(modId = "kubejs", versionRange = "[2001.6.3-build.18,)", suspects = {
        "dev.latvian.mods.kubejs.server.KubeJSReloadListener#resources",
        "dev.latvian.mods.kubejs.server.KubeJSReloadListener#recipeContext" }, description = "Clears `KubeJSReloadListener#resources` and `KubeJSReloadListener#recipeContext` when the server has stopped")
public class UntrackedIssue001 {
    private static final VarHandle RESOURCES;
    private static final VarHandle RECIPE_CONTEXT;

    static {
        RESOURCES = ReflectionHelper.getFieldFromClass(
                ReflectionHelper.getClass("dev.latvian.mods.kubejs.server.KubeJSReloadListener"), "resources",
                ReloadableServerResources.class, true);
        RECIPE_CONTEXT = ReflectionHelper.getFieldFromClass(
                ReflectionHelper.getClass("dev.latvian.mods.kubejs.server.KubeJSReloadListener"), "recipeContext",
                Object.class, true);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearOnStop);
    }

    // The next world sets both again before its recipes are loaded
    private void clearOnStop(ServerStoppedEvent event) {
        RESOURCES.set((Object) null);
        RECIPE_CONTEXT.set((Object) null);
    }
}
