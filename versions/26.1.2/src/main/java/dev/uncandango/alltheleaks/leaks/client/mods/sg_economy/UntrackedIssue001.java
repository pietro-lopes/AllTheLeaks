package dev.uncandango.alltheleaks.leaks.client.mods.sg_economy;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.neoforged.neoforge.common.NeoForge;
import net.sirgrantd.sg_economy.internal.gui.CurrencyDisplay;

import java.lang.invoke.VarHandle;

@Issue(modId = "sg_economy", versionRange = "[26.1.0,)", description = "Clears the last screen kept by `CurrencyDisplay` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle LAST_GUI;
    public static final VarHandle CACHED_DISPLAY_IMAGE;
    public static final VarHandle CACHED_DISPLAY_TEXT;

    static {
        LAST_GUI = ReflectionHelper.getFieldFromClass(CurrencyDisplay.class, "lastGui", AbstractContainerScreen.class,
                true);
        // These classes are from a library nested in the mod
        CACHED_DISPLAY_IMAGE = ReflectionHelper.getFieldFromClass(CurrencyDisplay.class, "cachedDisplayImage",
                ReflectionHelper.getClass("net.sirgrantd.celesthyd.api.gui.CelesthydImage"), true);
        CACHED_DISPLAY_TEXT = ReflectionHelper.getFieldFromClass(CurrencyDisplay.class, "cachedDisplayText",
                ReflectionHelper.getClass("net.sirgrantd.celesthyd.api.gui.CelesthydText"), true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearLastScreen);
    }

    // The image and the text also keep the screen. All of them are created again when another screen is shown
    private void clearLastScreen(UpdateableLevel.RenderEnginesUpdated event) {
        LAST_GUI.set((AbstractContainerScreen<?>) null);
        CACHED_DISPLAY_IMAGE.set((Object) null);
        CACHED_DISPLAY_TEXT.set((Object) null);
    }
}
