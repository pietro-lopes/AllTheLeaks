package dev.uncandango.alltheleaks.leaks.client.mods.jei;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import java.lang.invoke.VarHandle;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

// JEI 15.75.0.236 clears them itself
@Issue(modId = "jei", versionRange = "[15.28.1.165,15.75.0.236)", description = "Clears `AnvilHelper#ANVIL_MENU` and `GrindstoneHelper#GRINDSTONE_MENU` on clone and logout")
public class UntrackedIssue004 {
    private static final VarHandle ANVIL_MENU = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("mezz.jei.library.plugins.vanilla.anvil.AnvilHelper"), "ANVIL_MENU",
            AnvilMenu.class, true);
    private static final VarHandle GRINDSTONE_MENU = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("mezz.jei.library.plugins.vanilla.grindstone.GrindstoneHelper"),
            "GRINDSTONE_MENU", GrindstoneMenu.class, true);

    public UntrackedIssue004() {
        MinecraftForge.EVENT_BUS.addListener(this::clearMenusOnClone);
        MinecraftForge.EVENT_BUS.addListener(this::clearMenusOnLogout);
    }

    private void clearMenusOnClone(ClientPlayerNetworkEvent.Clone event) {
        clearMenus();
    }

    private void clearMenusOnLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        clearMenus();
    }

    // JEI creates them again when needed
    private void clearMenus() {
        ANVIL_MENU.set((AnvilMenu) null);
        GRINDSTONE_MENU.set((GrindstoneMenu) null);
    }
}
