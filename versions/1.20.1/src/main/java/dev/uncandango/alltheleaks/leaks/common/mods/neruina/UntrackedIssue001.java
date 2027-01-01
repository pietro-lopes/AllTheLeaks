package dev.uncandango.alltheleaks.leaks.common.mods.neruina;

import com.bawnorton.neruina.Neruina;
import com.bawnorton.neruina.handler.PersitanceHandler;
import com.bawnorton.neruina.handler.TickHandler;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;

@Issue(modId = "neruina", versionRange = "[3.2.0,)", description = "Clears `PersitanceHandler#level` and the mobs with errors in `TickHandler#recentErrors` and `TickHandler#tickingEntries` when the server stops")
public class UntrackedIssue001 {
    public static final VarHandle LEVEL;

    static {
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(Neruina.class, "getInstance", MethodType.methodType(Neruina.class), true);
        ReflectionHelper.getMethodFromClass(Neruina.class, "getTickHandler", MethodType.methodType(TickHandler.class),
                false);
        ReflectionHelper.getMethodFromClass(TickHandler.class, "init", MethodType.methodType(void.class), false);
        LEVEL = ReflectionHelper.getFieldFromClass(PersitanceHandler.class, "level", ServerLevel.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearServerState);
    }

    // The mod forgets the old mobs only when the next server starts, the level has saved them already
    private void clearServerState(ServerStoppedEvent event) {
        LEVEL.set((ServerLevel) null);
        Neruina.getInstance().getTickHandler().init();
    }
}
