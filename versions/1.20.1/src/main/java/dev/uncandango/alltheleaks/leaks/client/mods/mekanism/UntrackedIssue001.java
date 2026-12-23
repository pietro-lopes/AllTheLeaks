package dev.uncandango.alltheleaks.leaks.client.mods.mekanism;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import mekanism.common.Mekanism;
import net.minecraftforge.common.MinecraftForge;

@Issue(modId = "mekanism", versionRange = "[10.4.0,)", description = "Clears level from `Mekanism#playerState` when leaving a world")
public class UntrackedIssue001 {
    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearLevel);
    }

    private void clearLevel(UpdateableLevel.RenderEnginesUpdated event) {
        // On dimension change it was already replaced on level load
        if (event.getLevel() == null) {
            Mekanism.playerState.init(null);
        }
    }
}
