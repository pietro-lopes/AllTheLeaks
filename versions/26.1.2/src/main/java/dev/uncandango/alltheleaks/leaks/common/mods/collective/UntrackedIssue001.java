package dev.uncandango.alltheleaks.leaks.common.mods.collective;

import com.natamus.collective_common_neoforge.data.GlobalCaches;
import dev.uncandango.alltheleaks.annotation.Issue;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.util.HashMap;

@Issue(modId = "collective", versionRange = "[9.7,)", description = "Clears `GlobalCaches#unlockableRecipesSource` and `GlobalCaches#unlockableRecipesByIngredient` on server stopped")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        var dummy = GlobalCaches.unlockableRecipesSource;
        var dummy2 = GlobalCaches.unlockableRecipesByIngredient;
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearRecipeCache);
    }

    // The cache is built again when the next server needs it, until then it keeps the last one
    private void clearRecipeCache(ServerStoppedEvent event) {
        GlobalCaches.unlockableRecipesSource = null;
        GlobalCaches.unlockableRecipesByIngredient = new HashMap<>();
    }
}
