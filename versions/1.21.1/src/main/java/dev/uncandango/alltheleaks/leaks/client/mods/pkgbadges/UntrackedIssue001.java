package dev.uncandango.alltheleaks.leaks.client.mods.pkgbadges;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.neoforged.neoforge.common.NeoForge;
import pkgbadges.world.inventory.PokeFashionWorkshopGUIMenu;

@Issue(modId = "pkgbadges", versionRange = "[7.0,7.1)", description = "Clears `PokeFashionWorkshopGUIMenu#guistate` when the client level changes")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        var dummy = PokeFashionWorkshopGUIMenu.guistate;
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearButtons);
    }

    // Has the buttons of the last screen, which puts them there again when it opens
    private void clearButtons(UpdateableLevel.RenderEnginesUpdated event) {
        PokeFashionWorkshopGUIMenu.guistate.clear();
    }
}
