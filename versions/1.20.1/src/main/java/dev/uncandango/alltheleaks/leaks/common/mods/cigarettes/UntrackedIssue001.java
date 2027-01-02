package dev.uncandango.alltheleaks.leaks.common.mods.cigarettes;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.LevelEvent;

import java.util.Map;

@Issue(modId = "cigarettes", versionRange = "[1.0.4,)", description = "Removes unloaded levels from `BeetleStorage#CHUNKS` and `BeetleStorage#CURSOR`")
public class UntrackedIssue001 {
    private static final Map<?, ?> CHUNKS;
    private static final Map<?, ?> CURSOR;

    static {
        var storage = ReflectionHelper.getClass("ru.cigarettes.farming.BeetleStorage");
        CHUNKS = (Map<?, ?>) ReflectionHelper.getFieldFromClass(storage, "CHUNKS", Map.class, true).get();
        CURSOR = (Map<?, ?>) ReflectionHelper.getFieldFromClass(storage, "CURSOR", Map.class, true).get();
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::removeLevel);
    }

    private void removeLevel(LevelEvent.Unload event) {
        CHUNKS.remove(event.getLevel());
        CURSOR.remove(event.getLevel());
    }
}
