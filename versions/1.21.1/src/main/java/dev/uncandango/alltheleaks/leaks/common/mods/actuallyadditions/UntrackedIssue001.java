package dev.uncandango.alltheleaks.leaks.common.mods.actuallyadditions;

import de.ellpeck.actuallyadditions.mod.tile.TileEntityShockSuppressor;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

import java.util.List;

@Issue(modId = "actuallyadditions", versionRange = "[1.3.26,)", description = "Removes the shock suppressors of unloaded levels from `TileEntityShockSuppressor#SUPPRESSORS`")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(TileEntityShockSuppressor.class, "SUPPRESSORS", List.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearSuppressors);
    }

    // They remove themselves when their chunk unloads, but not when the block is broken
    private void clearSuppressors(LevelEvent.Unload event) {
        if (!event.getLevel().isClientSide()) {
            TileEntityShockSuppressor.SUPPRESSORS.removeIf(
                    suppressor -> suppressor.getLevel() == event.getLevel());
        }
    }
}
