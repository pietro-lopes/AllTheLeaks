package dev.uncandango.alltheleaks.leaks.client.mods.mts;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "mts", versionRange = "[25.0.0,)", description = "Clears `VehicleEntityCarrier#clientPlayerCarrier` on client level update")
public class UntrackedIssue002 {
    private static final VarHandle CLIENT_PLAYER_CARRIER;

    static {
        var carrier = ReflectionHelper
                .getClass("minecrafttransportsimulator.entities.instances.VehicleEntityCarrier");
        CLIENT_PLAYER_CARRIER = ReflectionHelper.getFieldFromClass(carrier, "clientPlayerCarrier", carrier, true);
    }

    public UntrackedIssue002() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearOnRenderEngineUpdate);
    }

    private void clearOnRenderEngineUpdate(UpdateableLevel.RenderEnginesUpdated event) {
        // Set again every tick while the player is standing on a vehicle
        CLIENT_PLAYER_CARRIER.set((Object) null);
    }
}
