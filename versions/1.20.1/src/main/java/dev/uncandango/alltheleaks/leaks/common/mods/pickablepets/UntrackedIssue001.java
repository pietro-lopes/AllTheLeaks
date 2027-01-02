package dev.uncandango.alltheleaks.leaks.common.mods.pickablepets;

import com.shiftthedev.pickablepets.utils.CachedPets;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;

import java.lang.invoke.MethodType;

@Issue(modId = "pickablepets", versionRange = "[1.3.2,)", description = "Calls `CachedPets#clearData` when the server stops, the mod only does it before the next one starts", suspects = {
        "com.shiftthedev.pickablepets.utils.CachedPets#overworldLevel",
        "com.shiftthedev.pickablepets.utils.CachedPets#pets" })
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(CachedPets.class, "clearData", MethodType.methodType(void.class), true);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearPets);
    }

    // The levels are saved by now, and the pets with them
    private void clearPets(ServerStoppedEvent event) {
        CachedPets.clearData();
    }
}
