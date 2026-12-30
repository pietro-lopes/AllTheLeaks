package dev.uncandango.alltheleaks.leaks.client.mods.aquamirae;

import dev.obscuria.aquamirae.client.BlizzardContext;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "aquamirae", versionRange = "[7.2.13,)", description = "Clears `BlizzardContext#sound`, which has the player, when the client level changes")
public class UntrackedIssue002 {
    public static final VarHandle SOUND;

    static {
        SOUND = ReflectionHelper.getFieldFromClass(BlizzardContext.class, "sound",
                ReflectionHelper.getClass("dev.obscuria.aquamirae.client.sound.BlizzardSoundInstance"), true);
    }

    public UntrackedIssue002() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearSound);
    }

    // The mod only checks the sound while there is a player, and starts a new one in the next blizzard
    private void clearSound(UpdateableLevel.RenderEnginesUpdated event) {
        SOUND.set((Object) null);
    }
}
