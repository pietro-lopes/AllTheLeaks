package dev.uncandango.alltheleaks.leaks.client.mods.weaversparadise;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.neoforged.neoforge.common.NeoForge;
import xox.labvorty.weaversparadise.gui.menu.ClothcraftingMenu;

@Issue(modId = "weaversparadise", versionRange = "[1.6.4,1.7)", description = "Clears `ClothcraftingMenu#guistate` when the client level changes")
public class UntrackedIssue002 {
    static {
        // runtime integrity check
        var dummy = ClothcraftingMenu.guistate;
    }

    public UntrackedIssue002() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearButtons);
    }

    // Has the buttons of the last screen, which puts them there again when it opens
    private void clearButtons(UpdateableLevel.RenderEnginesUpdated event) {
        ClothcraftingMenu.guistate.clear();
    }
}
