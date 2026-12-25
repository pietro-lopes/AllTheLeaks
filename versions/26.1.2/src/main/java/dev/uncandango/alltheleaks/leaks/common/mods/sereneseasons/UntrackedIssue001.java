package dev.uncandango.alltheleaks.leaks.common.mods.sereneseasons;

import dev.uncandango.alltheleaks.annotation.Issue;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;
import sereneseasons.season.SeasonHandler;

@Issue(modId = "sereneseasons", versionRange = "[26.1.2.0.3,)", description = "Removes unloaded levels from `SeasonHandler#lastDayTimes` and `SeasonHandler#updateTicks`")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        var dummy = SeasonHandler.lastDayTimes;
        var dummy2 = SeasonHandler.updateTicks;
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearLevelFromSeasonHandler);
    }

    private void clearLevelFromSeasonHandler(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide())
            return;
        SeasonHandler.lastDayTimes.remove(event.getLevel());
        SeasonHandler.updateTicks.remove(event.getLevel());
    }
}
