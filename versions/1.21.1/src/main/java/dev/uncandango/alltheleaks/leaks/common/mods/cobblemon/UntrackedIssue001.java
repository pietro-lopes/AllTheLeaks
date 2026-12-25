package dev.uncandango.alltheleaks.leaks.common.mods.cobblemon;

import com.cobblemon.mod.common.CobblemonBlocks;
import dev.uncandango.alltheleaks.annotation.Issue;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

@Issue(modId = "cobblemon", versionRange = "[1.8.4,)", description = "Clears `HabitatBlock#level` when that level unloads")
public class UntrackedIssue001 {
    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearLevel);
    }

    // The block has the level of the last habitat block, which can belong to the client or the server
    private void clearLevel(LevelEvent.Unload event) {
        if (CobblemonBlocks.HABITAT_BLOCK.getLevel() == event.getLevel())
            CobblemonBlocks.HABITAT_BLOCK.setLevel(null);
    }
}
