package dev.uncandango.alltheleaks.leaks.common.mods.aaron;

import dev.aaronhowser.mods.aaron.fake_player.BetterFakePlayerFactory;
import dev.uncandango.alltheleaks.annotation.Issue;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

@Issue(modId = "aaron", versionRange = "[1.24.1,)", description = "Removes the fake players of unloaded levels from `BetterFakePlayerFactory#fakePlayers`")
public class UntrackedIssue001 {
    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearFakePlayers);
    }

    // The mod has the method for it but never calls it
    private void clearFakePlayers(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level)
            BetterFakePlayerFactory.INSTANCE.unloadLevel(level);
    }
}
