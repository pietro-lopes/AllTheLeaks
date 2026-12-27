package dev.uncandango.alltheleaks.leaks.client.mods.sophisticatedcore;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.p3pp3rf1y.sophisticatedcore.inventory.ItemStackKey;
import net.p3pp3rf1y.sophisticatedcore.inventory.StorageWrapperRepository;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "sophisticatedcore", versionRange = "[0.6.23,)", description = "Clears `ItemStackKey#CACHE` when a screen closes and `StorageWrapperRepository` on client level unload")
public class UntrackedIssue001 {
    public static final VarHandle CACHE;

    static {
        CACHE = ReflectionHelper.getFieldFromClass(ItemStackKey.class, "CACHE", Map.class, true);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(StorageWrapperRepository.class, "clearCache",
                MethodType.methodType(void.class), true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearItemStackCache);
        gameBus.addListener(this::clearItemStackCacheLevelUnload);
    }

    private void clearItemStackCacheLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            StorageWrapperRepository.clearCache();
        }
    }

    private void clearItemStackCache(ScreenEvent.Closing event) {
        if (Minecraft.getInstance().player != null) {
            var cacheMap = (Map<ItemStack, ItemStackKey>) CACHE.get();
            cacheMap.clear();
        }
    }
}
