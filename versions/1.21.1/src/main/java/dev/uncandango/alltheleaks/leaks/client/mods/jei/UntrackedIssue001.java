package dev.uncandango.alltheleaks.leaks.client.mods.jei;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.core.main.accessor.RecipeTransferManagerAccessor;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import mezz.jei.api.recipe.transfer.IRecipeTransferManager;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.common.Internal;
import mezz.jei.library.runtime.JeiRuntime;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

import java.lang.invoke.MethodType;

@Issue(modId = "jei", versionRange = "[19.19.5.232,19.70)", mixins = "main.accessor.RecipeTransferManagerAccessor", description = "Clears `RecipeTransferManager#unsupportedContainers` on client level unload and clone")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(Internal.class, "getJeiRuntime", MethodType.methodType(IJeiRuntime.class),
                true);
        ReflectionHelper.getMethodFromClass(JeiRuntime.class, "getRecipeTransferManager",
                MethodType.methodType(IRecipeTransferManager.class), false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearCachedInventories);
        gameBus.addListener(this::clearCachedInventoriesOnLevelUnload);
    }

    private void clearCachedInventoriesOnLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            clear();
        }
    }

    private void clear() {
        try {
            var runTime = (JeiRuntime) Internal.getJeiRuntime();
            if (runTime.getRecipeTransferManager() instanceof RecipeTransferManagerAccessor accessor) {
                accessor.getUnsupportedContainers().clear();
            }
        } catch (Exception ignored) {
        }
    }

    private void clearCachedInventories(ClientPlayerNetworkEvent.Clone event) {
        clear();
    }
}
