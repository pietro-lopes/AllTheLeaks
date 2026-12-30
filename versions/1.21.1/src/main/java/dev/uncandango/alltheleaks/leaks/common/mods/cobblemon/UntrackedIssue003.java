package dev.uncandango.alltheleaks.leaks.common.mods.cobblemon;

import com.cobblemon.mod.common.util.MoLangExtensionsKt;
import dev.uncandango.alltheleaks.annotation.Issue;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

@Issue(modId = "cobblemon", versionRange = "[1.8.4,)", description = "Removes the last entity from `MoLangExtensionsKt#mainThreadRuntime` when the server stops")
public class UntrackedIssue003 {
    public UntrackedIssue003() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::removeEntity);
    }

    // The tasks of Pokemon and NPCs set it again each time before they use the runtime
    private void removeEntity(ServerStoppedEvent event) {
        MoLangExtensionsKt.getMainThreadRuntime().getEnvironment().query.functions.remove("entity");
    }
}
