package dev.uncandango.alltheleaks.leaks.client.mods.olympusmythology;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "olympusmythology", versionRange = "[1.1.5,)", description = "Clears `LivingEntityRenderer#olympus$renderedEntity` after the entity is rendered and when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle RENDERED_ENTITY;
    public static final VarHandle RENDERERS;

    static {
        // Added by a mixin of the mod
        RENDERED_ENTITY = ReflectionHelper.getFieldFromClass(LivingEntityRenderer.class, "olympus$renderedEntity",
                LivingEntity.class, false);
        RENDERERS = ReflectionHelper.getFieldFromClass(EntityRenderDispatcher.class, "renderers", Map.class, false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearAfterRender);
        gameBus.addListener(this::clearOnLevelChange);
    }

    // Only used while the entity is rendered
    private void clearAfterRender(RenderLivingEvent.Post<?, ?> event) {
        RENDERED_ENTITY.set((LivingEntityRenderer<?, ?>) event.getRenderer(), (LivingEntity) null);
    }

    // Some renderers of other mods, like the tiger of Alex's Mobs, draw the entity themselves and never post the event
    private void clearOnLevelChange(UpdateableLevel.RenderEnginesUpdated event) {
        var renderers = (Map<?, ?>) RENDERERS.get(Minecraft.getInstance().getEntityRenderDispatcher());
        renderers.values().forEach(renderer -> {
            if (renderer instanceof LivingEntityRenderer<?, ?> livingRenderer)
                RENDERED_ENTITY.set((LivingEntityRenderer<?, ?>) livingRenderer, (LivingEntity) null);
        });
    }
}
