package dev.uncandango.alltheleaks.leaks.client.mods.knightlib;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import dev.xylonity.knightlib.client.animation.model.KnightLibLivingModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "knightlib", versionRange = "[2.2.0,)", description = "Clears `KnightLibLivingModel#activeEntity` when the client level changes")
public class UntrackedIssue003 {
    public static final VarHandle RENDERERS;
    public static final VarHandle ACTIVE_ENTITY;

    static {
        RENDERERS = ReflectionHelper.getFieldFromClass(EntityRenderDispatcher.class, "renderers", Map.class, false);
        ACTIVE_ENTITY = ReflectionHelper.getFieldFromClass(KnightLibLivingModel.class, "activeEntity",
                LivingEntity.class, false);
    }

    public UntrackedIssue003() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearActiveEntity);
    }

    // Set again each time the model is animated
    private void clearActiveEntity(UpdateableLevel.RenderEnginesUpdated event) {
        var renderers = (Map<?, ?>) RENDERERS.get(Minecraft.getInstance().getEntityRenderDispatcher());
        renderers.values().forEach(renderer -> {
            if (renderer instanceof LivingEntityRenderer<?, ?> livingRenderer
                    && livingRenderer.getModel() instanceof KnightLibLivingModel<?> model)
                ACTIVE_ENTITY.set((KnightLibLivingModel<?>) model, (LivingEntity) null);
        });
    }
}
