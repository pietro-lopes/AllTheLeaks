package dev.uncandango.alltheleaks.leaks.client.mods.mts;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import mcinterface1201.InterfaceClient;
import minecrafttransportsimulator.mcinterface.AWrapperWorld;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "mts", versionRange = "[25.0.0,)", description = "Clears `InterfaceClient#projectionViewEntity`, `DynamicLightSystem#lastWorld` and `VehicleEntityCarrier#clientPlayerCarrier` on client level update")
public class UntrackedIssue002 {
    private static final VarHandle PROJECTION_VIEW_ENTITY;
    private static final VarHandle LAST_WORLD;
    private static final VarHandle CLIENT_PLAYER_CARRIER;

    static {
        PROJECTION_VIEW_ENTITY = ReflectionHelper.getFieldFromClass(InterfaceClient.class, "projectionViewEntity",
                Entity.class, true);
        LAST_WORLD = ReflectionHelper.getFieldFromClass(
                ReflectionHelper.getClass("minecrafttransportsimulator.rendering.dynamiclight.DynamicLightSystem"),
                "lastWorld", AWrapperWorld.class, true);
        var carrier = ReflectionHelper
                .getClass("minecrafttransportsimulator.entities.instances.VehicleEntityCarrier");
        CLIENT_PLAYER_CARRIER = ReflectionHelper.getFieldFromClass(carrier, "clientPlayerCarrier", carrier, true);
    }

    public UntrackedIssue002() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearOnRenderEngineUpdate);
    }

    private void clearOnRenderEngineUpdate(UpdateableLevel.RenderEnginesUpdated event) {
        PROJECTION_VIEW_ENTITY.set((Entity) null);
        LAST_WORLD.set((AWrapperWorld) null);
        // Set again every tick while the player is standing on a vehicle
        CLIENT_PLAYER_CARRIER.set((Object) null);
    }
}
