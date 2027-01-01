package dev.uncandango.alltheleaks.leaks.client.mods.tacz_mechanics;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import ru.liko.tacz_mechanics.client.sound.SoundSourceTracker;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "tacz_mechanics", versionRange = "[0.1.0,)", description = "Removes the sounds that ended from `SoundSourceTracker#sourceMap` every second")
public class UntrackedIssue001 {
    public static final VarHandle SOURCE_MAP;
    private static final int INTERVAL = 20;

    private int ticks;

    static {
        SOURCE_MAP = ReflectionHelper.getFieldFromClass(SoundSourceTracker.class, "sourceMap", Map.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::removeEndedSounds);
    }

    // The mod only removes the sounds that are stopped before their end
    @SuppressWarnings("unchecked")
    private void removeEndedSounds(ClientTickEvent.Post event) {
        if (++ticks < INTERVAL)
            return;
        ticks = 0;
        var sounds = (Map<SoundInstance, Integer>) SOURCE_MAP.get();
        if (!sounds.isEmpty()) {
            var manager = Minecraft.getInstance().getSoundManager();
            sounds.keySet().removeIf(sound -> !manager.isActive(sound));
        }
    }
}
