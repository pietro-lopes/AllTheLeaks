package dev.uncandango.alltheleaks.leaks.common.mods.neruina;

import com.bawnorton.neruina.handler.PersitanceHandler;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import java.lang.invoke.VarHandle;

@Issue(modId = "neruina", versionRange = "[3.1.0,)", description = "Clears `PersitanceHandler#level` when the server stops")
public class UntrackedIssue001 {
    public static final VarHandle LEVEL;

    static {
        LEVEL = ReflectionHelper.getFieldFromClass(PersitanceHandler.class, "level", ServerLevel.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearLevel);
    }

    private void clearLevel(ServerStoppedEvent event) {
        LEVEL.set((ServerLevel) null);
    }
}
