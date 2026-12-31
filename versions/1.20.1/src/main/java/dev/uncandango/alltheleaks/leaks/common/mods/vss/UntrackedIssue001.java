package dev.uncandango.alltheleaks.leaks.common.mods.vss;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;

import java.lang.invoke.VarHandle;
import java.util.Set;

@Issue(modId = "vss", versionRange = "[0.3.8-forge-1.20.1,)", description = "Removes unloaded levels from `BlockEntityTickerCompactor#REQUESTED_LEVELS`. The mod only does it in the next tick of the level")
public class UntrackedIssue001 {
    public static final VarHandle REQUESTED_LEVELS;

    static {
        REQUESTED_LEVELS = ReflectionHelper.getFieldFromClass(
                ReflectionHelper.getClass("dev.xantha.vss.common.BlockEntityTickerCompactor"), "REQUESTED_LEVELS",
                Set.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::removeUnloaded);
        gameBus.addListener(this::removeOnServerStopped);
    }

    private void removeUnloaded(LevelEvent.Unload event) {
        levels().remove(event.getLevel());
    }

    // In case that chunks were unloaded after the event of their level
    private void removeOnServerStopped(ServerStoppedEvent event) {
        levels().removeIf(level -> !level.isClientSide());
    }

    @SuppressWarnings("unchecked")
    private static Set<Level> levels() {
        return (Set<Level>) REQUESTED_LEVELS.get();
    }
}
