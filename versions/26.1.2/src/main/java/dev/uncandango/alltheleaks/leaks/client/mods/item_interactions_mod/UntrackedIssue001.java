package dev.uncandango.alltheleaks.leaks.client.mods.item_interactions_mod;

import dev.mineland.item_interactions_mod.CarriedInteractions.GuiParticleSpawnersLogic;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;
import java.lang.invoke.MethodType;
import java.util.List;

@Issue(modId = "item_interactions_mod", versionRange = "[2.2.7-mc26.1.2,)", description = "Clears `GuiParticleSpawnersLogic#slots` when the player leaves or is replaced")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(GuiParticleSpawnersLogic.class, "slots", List.class, true);
        ReflectionHelper.getMethodFromClass(GuiParticleSpawnersLogic.class, "reset", MethodType.methodType(void.class),
                true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearOnLogout);
        gameBus.addListener(this::clearOnClone);
    }

    private void clearOnLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        GuiParticleSpawnersLogic.reset();
    }

    private void clearOnClone(ClientPlayerNetworkEvent.Clone event) {
        GuiParticleSpawnersLogic.reset();
    }
}
