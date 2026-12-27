package dev.uncandango.alltheleaks.leaks.common.mods.firespreadtweaks;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;

import java.lang.invoke.VarHandle;
import java.util.HashMap;

// Same as UntrackedIssue001, after the mod moved to com.serilum
@Issue(modId = "firespreadtweaks", versionRange = "[2.9,3.0)", description = "Removes unloaded server level from `FireSpreadEvent#firepositions`")
public class UntrackedIssue002 {
    public static final VarHandle FIRE_POSITIONS;

    static {
        FIRE_POSITIONS = ReflectionHelper.getFieldFromClass(
                ReflectionHelper.getClass("com.serilum.firespreadtweaks_common_forge.events.FireSpreadEvent"),
                "firepositions", HashMap.class, true);
    }

    public UntrackedIssue002() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(EventPriority.LOWEST, this::clearOnLevelUnload);
    }

    private void clearOnLevelUnload(LevelEvent.Unload event) {
        if (!event.getLevel().isClientSide()) {
            ((HashMap) FIRE_POSITIONS.get()).remove(event.getLevel());
        }
    }
}
