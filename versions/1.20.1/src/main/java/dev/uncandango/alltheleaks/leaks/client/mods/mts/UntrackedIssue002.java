package dev.uncandango.alltheleaks.leaks.client.mods.mts;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import mcinterface1201.InterfaceClient;
import minecrafttransportsimulator.mcinterface.AWrapperWorld;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "mts", versionRange = "[25.0.0,)", description = "Clears `InterfaceClient#projectionViewEntity` and `DynamicLightSystem#lastWorld` on client level update")
public class UntrackedIssue002 {
    private static final VarHandle PROJECTION_VIEW_ENTITY;
    private static final VarHandle LAST_WORLD;

    static {
        PROJECTION_VIEW_ENTITY = ReflectionHelper.getFieldFromClass(InterfaceClient.class, "projectionViewEntity",
                Entity.class, true);
        LAST_WORLD = ReflectionHelper.getFieldFromClass(
                ReflectionHelper.getClass("minecrafttransportsimulator.rendering.dynamiclight.DynamicLightSystem"),
                "lastWorld", AWrapperWorld.class, true);
    }

    public UntrackedIssue002() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearOnRenderEngineUpdate);
    }

    private void clearOnRenderEngineUpdate(UpdateableLevel.RenderEnginesUpdated event) {
        PROJECTION_VIEW_ENTITY.set((Entity) null);
        LAST_WORLD.set((AWrapperWorld) null);
    }
}
