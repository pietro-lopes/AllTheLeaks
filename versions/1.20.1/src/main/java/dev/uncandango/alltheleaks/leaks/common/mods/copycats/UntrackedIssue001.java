package dev.uncandango.alltheleaks.leaks.common.mods.copycats;

import com.copycatsplus.copycats.utility.LogicalSidedProvider;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;
import java.lang.invoke.MethodType;
import java.util.function.Supplier;

@Issue(modId = "copycats", versionRange = "[3.0.1,)", description = "Clears `LogicalSidedProvider#server` when the server stops", suspects = {
        "com.copycatsplus.copycats.utility.LogicalSidedProvider#server",
        "com.copycatsplus.copycats.forge.CopycatsImpl$$Lambda#arg$1" }, through = "com.copycatsplus.copycats.utility.LogicalSidedProvider")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(LogicalSidedProvider.class, "setServer",
                MethodType.methodType(void.class, Supplier.class), true);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearServer);
    }

    private void clearServer(ServerStoppedEvent event) {
        LogicalSidedProvider.setServer(null);
    }
}
