package dev.uncandango.alltheleaks.leaks.client.mods.minecraft;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.SessionSearchTrees;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "minecraft", versionRange = "[26.1.2]", description = "Stops the recipe entry of `SessionSearchTrees#reloaders` from keeping the level it was created with")
public class UntrackedIssue002 {
    public static final VarHandle RELOADERS;
    public static final VarHandle RECIPE_COLLECTIONS;

    static {
        RELOADERS = ReflectionHelper.getFieldFromClass(SessionSearchTrees.class, "reloaders", Map.class, false);
        RECIPE_COLLECTIONS = ReflectionHelper.getFieldFromClass(SessionSearchTrees.class, "RECIPE_COLLECTIONS",
                SessionSearchTrees.Key.class, true);
    }

    public UntrackedIssue002() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::replaceRecipeReloader);
    }

    @SuppressWarnings("unchecked")
    private void replaceRecipeReloader(UpdateableLevel.RenderEnginesUpdated event) {
        var minecraft = Minecraft.getInstance();
        var connection = minecraft.getConnection();
        if (connection == null)
            return;
        var searchTrees = connection.searchTrees();
        var reloaders = (Map<SessionSearchTrees.Key, Runnable>) RELOADERS.get(searchTrees);
        // Only runs when the language changes, the level and player are looked up at that time
        reloaders.computeIfPresent((SessionSearchTrees.Key) RECIPE_COLLECTIONS.get(), (key, reloader) -> () -> {
            if (minecraft.player != null && minecraft.level != null) {
                searchTrees.updateRecipes(minecraft.player.getRecipeBook(), minecraft.level);
            }
        });
    }
}
