package dev.uncandango.alltheleaks.leaks.common.mods.townstead;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;

import java.util.Map;

@Issue(modId = "townstead", versionRange = "[0.8.0,)", description = "Clears `EntityGlowSync#SENT` when the server stops, its weak keys are only removed when the map is used again", suspects = {
        "com.aetherianartificer.townstead.root.ability.EntityGlowSync#SENT",
        "com.aetherianartificer.townstead.root.ability.EntityGlowSync$Sent#level" })
public class UntrackedIssue001 {
    private static final Map<?, ?> SENT;

    static {
        var glowSync = ReflectionHelper.getClass("com.aetherianartificer.townstead.root.ability.EntityGlowSync");
        SENT = (Map<?, ?>) ReflectionHelper.getFieldFromClass(glowSync, "SENT", Map.class, true).get();
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearLevels);
    }

    private void clearLevels(ServerStoppedEvent event) {
        SENT.clear();
    }
}
