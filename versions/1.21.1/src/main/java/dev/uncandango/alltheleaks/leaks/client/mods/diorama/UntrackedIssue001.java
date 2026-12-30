package dev.uncandango.alltheleaks.leaks.client.mods.diorama;

import dev.diorama.render.NightLook;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "diorama", versionRange = "[0.13.0,)", description = "Clears `NightLook#shownFor` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle SHOWN_FOR;

    static {
        SHOWN_FOR = ReflectionHelper.getFieldFromClass(NightLook.class, "shownFor", ClientLevel.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearLevel);
    }

    private void clearLevel(UpdateableLevel.RenderEnginesUpdated event) {
        SHOWN_FOR.set((ClientLevel) null);
    }
}
