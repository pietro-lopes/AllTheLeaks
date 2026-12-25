package dev.uncandango.alltheleaks.leaks.client.mods.iceandfire;

import com.iafenvoy.iceandfire.render.entity.StoneStatueEntityRenderer;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "iceandfire", versionRange = "[2.0-beta.17,)", description = "Clears `StoneStatueEntityRenderer#hollowEntityMap` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle RENDERERS;
    public static final VarHandle HOLLOW_ENTITY_MAP;

    static {
        RENDERERS = ReflectionHelper.getFieldFromClass(EntityRenderDispatcher.class, "renderers", Map.class, false);
        HOLLOW_ENTITY_MAP = ReflectionHelper.getFieldFromClass(StoneStatueEntityRenderer.class, "hollowEntityMap",
                Map.class, false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearStatues);
    }

    // The trapped entities are created once for each type and never removed
    private void clearStatues(UpdateableLevel.RenderEnginesUpdated event) {
        var renderers = (Map<?, ?>) RENDERERS.get(Minecraft.getInstance().getEntityRenderDispatcher());
        renderers.values().forEach(renderer -> {
            if (renderer instanceof StoneStatueEntityRenderer statueRenderer)
                ((Map<?, ?>) HOLLOW_ENTITY_MAP.get(statueRenderer)).clear();
        });
    }
}
