package dev.uncandango.alltheleaks.leaks.client.mods.viltrumiteflight;

import dev.baranhan.viltrumiteflight.client.FlightInputHandler;
import dev.baranhan.viltrumiteflight.client.sound.FlightWindSoundInstance;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "viltrumiteflight", versionRange = "[1.6.8,)", description = "Clears `FlightInputHandler#windSound` on client player clone and when leaving, the sound stops by itself then", suspects = {
        "dev.baranhan.viltrumiteflight.client.sound.FlightWindSoundInstance#player",
        "dev.baranhan.viltrumiteflight.client.sound.FlightWindSoundInstance#omniPlayer" })
public class UntrackedIssue001 {
    public static final VarHandle WIND_SOUND;

    static {
        WIND_SOUND = ReflectionHelper.getFieldFromClass(FlightInputHandler.class, "windSound",
                FlightWindSoundInstance.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearOnClone);
        gameBus.addListener(this::clearOnLeave);
    }

    private void clearOnClone(ClientPlayerNetworkEvent.Clone event) {
        WIND_SOUND.set((FlightWindSoundInstance) null);
    }

    private void clearOnLeave(ClientPlayerNetworkEvent.LoggingOut event) {
        WIND_SOUND.set((FlightWindSoundInstance) null);
    }
}
