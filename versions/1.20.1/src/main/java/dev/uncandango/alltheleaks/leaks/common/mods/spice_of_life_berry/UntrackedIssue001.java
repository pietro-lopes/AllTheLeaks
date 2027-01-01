package dev.uncandango.alltheleaks.leaks.common.mods.spice_of_life_berry;

import com.mistrberry.spiceoflifeberry.CravingUnlockManager;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;
import java.lang.invoke.VarHandle;

@Issue(modId = "spice_of_life_berry", versionRange = "[0.3,)", description = "Clears `CravingUnlockManager#cachedManager` when the server stops")
public class UntrackedIssue001 {
    public static final VarHandle CACHED_MANAGER;

    static {
        CACHED_MANAGER = ReflectionHelper.getFieldFromClass(CravingUnlockManager.class, "cachedManager",
                RecipeManager.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearCachedManager);
    }

    // The other caches are only used while this one is the recipe manager of the server
    private void clearCachedManager(ServerStoppedEvent event) {
        CACHED_MANAGER.set((RecipeManager) null);
    }
}
