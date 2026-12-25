package dev.uncandango.alltheleaks.leaks.client.mods.netherman;

import com.benji.netherman.client.events.ClientZoneAmbientEvents;
import com.benji.netherman.client.sound.ZoneAmbientSoundInstance;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "netherman", versionRange = "[1.1.4.12,)", description = "Clears `ClientZoneAmbientEvents#currentAmbientSound` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle CURRENT_AMBIENT_SOUND;
    public static final VarHandle LAST_ZONE_TYPE;

    static {
        CURRENT_AMBIENT_SOUND = ReflectionHelper.getFieldFromClass(ClientZoneAmbientEvents.class,
                "currentAmbientSound", ZoneAmbientSoundInstance.class, true);
        LAST_ZONE_TYPE = ReflectionHelper.getFieldFromClass(ClientZoneAmbientEvents.class, "lastZoneType", int.class,
                true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearSound);
    }

    // The sound belongs to the old player. Without a last zone it starts again for the new one, if it is still in a
    // zone
    private void clearSound(UpdateableLevel.RenderEnginesUpdated event) {
        var sound = (ZoneAmbientSoundInstance) CURRENT_AMBIENT_SOUND.get();
        if (sound == null)
            return;
        Minecraft.getInstance().getSoundManager().stop(sound);
        CURRENT_AMBIENT_SOUND.set((ZoneAmbientSoundInstance) null);
        LAST_ZONE_TYPE.set(-1);
    }
}
