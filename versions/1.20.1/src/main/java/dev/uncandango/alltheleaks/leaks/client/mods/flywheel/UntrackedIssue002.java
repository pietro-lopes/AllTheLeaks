package dev.uncandango.alltheleaks.leaks.client.mods.flywheel;

import dev.uncandango.alltheleaks.annotation.Issue;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;

import java.util.concurrent.atomic.AtomicInteger;

@Issue(modId = "flywheel", versionRange = "[1.0.0,)", mixins = "main.LevelAttachedMixin", description = "Stops chunk building threads from recreating the `VisualizationManagerImpl` of an unloaded client level")
public class UntrackedIssue002 {
    public static final AtomicInteger lastUnloadedLevelHash = new AtomicInteger();

    public UntrackedIssue002() {
        var gameBus = MinecraftForge.EVENT_BUS;
        // Before Flywheel removes the level, which is still the current one of the game until the event ends
        gameBus.addListener(EventPriority.HIGHEST, this::getHashOfUnloadedClientLevels);
    }

    private void getHashOfUnloadedClientLevels(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ClientLevel cl) {
            lastUnloadedLevelHash.set(System.identityHashCode(cl));
        }
    }
}
