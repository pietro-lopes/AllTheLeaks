package dev.uncandango.alltheleaks.leaks.client.mods.olympusmythology;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "olympusmythology", versionRange = "[1.1.5,)", description = "Clears `LivingEntityRenderer#olympus$renderedEntity` after the entity is rendered")
public class UntrackedIssue001 {
    public static final VarHandle RENDERED_ENTITY;

    static {
        // Added by a mixin of the mod
        RENDERED_ENTITY = ReflectionHelper.getFieldFromClass(LivingEntityRenderer.class, "olympus$renderedEntity",
                LivingEntity.class, false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearAfterRender);
    }

    // Only used while the entity is rendered
    private void clearAfterRender(RenderLivingEvent.Post<?, ?> event) {
        RENDERED_ENTITY.set((LivingEntityRenderer<?, ?>) event.getRenderer(), (LivingEntity) null);
    }
}
