package dev.uncandango.alltheleaks.leaks.client.mods.easy_villagers;

import de.maxhenkel.easyvillagers.corelib.CachedMap;
import de.maxhenkel.easyvillagers.items.BlockItemDataCache;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;

@Issue(modId = "easy_villagers", versionRange = "[1.1.49+26.1.2,)", description = "Clears `BlockItemDataCache#CACHE` and the item atlas of the GUI, which has its block entities as keys, when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle CACHE;
    public static final VarHandle GUI_RENDERER;
    public static final MethodHandle INVALIDATE_ITEM_ATLAS;

    static {
        CACHE = ReflectionHelper.getFieldFromClass(BlockItemDataCache.class, "CACHE", CachedMap.class, true);
        GUI_RENDERER = ReflectionHelper.getFieldFromClass(GameRenderer.class, "guiRenderer", GuiRenderer.class, false);
        INVALIDATE_ITEM_ATLAS = ReflectionHelper.getMethodFromClass(GuiRenderer.class, "invalidateItemAtlas",
                MethodType.methodType(void.class), false);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(CachedMap.class, "clear", MethodType.methodType(void.class), false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearBlockEntities);
    }

    // The cache only removes old entries when it is used. The atlas is created again with the next frame that has items
    private void clearBlockEntities(UpdateableLevel.RenderEnginesUpdated event) {
        ((CachedMap<?, ?>) CACHE.get()).clear();
        var guiRenderer = (GuiRenderer) GUI_RENDERER.get(Minecraft.getInstance().gameRenderer);
        try {
            INVALIDATE_ITEM_ATLAS.invoke(guiRenderer);
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }
}
