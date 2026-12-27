package dev.uncandango.alltheleaks.leaks.client.mods.jei;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import java.lang.invoke.VarHandle;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

@Issue(modId = "jei", versionRange = "[15.59.0.210,)", mixins = "main.RecipeTransferManagerMixin", description = "Clears `AnvilHelper#ANVIL_MENU`, `GrindstoneHelper#GRINDSTONE_MENU` and `RecipeTransferManager#unsupportedContainers` on client player update")
public class UntrackedIssue004 {
    private static final VarHandle ANVIL_MENU = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("mezz.jei.library.plugins.vanilla.anvil.AnvilHelper"), "ANVIL_MENU",
            AnvilMenu.class, true);
    private static final VarHandle GRINDSTONE_MENU = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("mezz.jei.library.plugins.vanilla.grindstone.GrindstoneHelper"),
            "GRINDSTONE_MENU", GrindstoneMenu.class, true);

    public UntrackedIssue004() {
        MinecraftForge.EVENT_BUS.addListener(this::clearMenus);
    }

    // JEI creates them again when needed
    private void clearMenus(ClientPlayerNetworkEvent.Clone event) {
        ANVIL_MENU.set((AnvilMenu) null);
        GRINDSTONE_MENU.set((GrindstoneMenu) null);
    }
}
