package dev.uncandango.alltheleaks.leaks.client.mods.fabric_rendering_v1;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "fabric_rendering_v1", versionRange = "*", description = "Clears level and entity from `WorldRenderContextImpl` on client level update")
public class UntrackedIssue001 {
    private static final VarHandle CONTEXT;
    private static final VarHandle WORLD;
    private static final VarHandle ENTITY;

    static {
        var context = ReflectionHelper
                .getClass("net.fabricmc.fabric.impl.client.rendering.WorldRenderContextImpl");
        // Added to LevelRenderer by Fabric's WorldRendererMixin
        CONTEXT = ReflectionHelper.getFieldFromClass(LevelRenderer.class, "context", context, false);
        WORLD = ReflectionHelper.getFieldFromClass(context, "world", ClientLevel.class, false);
        ENTITY = ReflectionHelper.getFieldFromClass(context, "entity", Entity.class, false);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearContext);
    }

    private void clearContext(UpdateableLevel.RenderEnginesUpdated event) {
        Object context = CONTEXT.get(Minecraft.getInstance().levelRenderer);
        WORLD.set(context, (ClientLevel) null);
        ENTITY.set(context, (Entity) null);
    }
}
