package dev.uncandango.alltheleaks.leaks.client.mods.iceandfire;

import com.iafenvoy.iceandfire.render.entity.StoneStatueEntityRenderer;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "iceandfire", versionRange = "[2.2.3,)", description = "Clears `StoneStatueEntityRenderer#cachedLevel` and `hollowEntityMap` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle RENDERERS;
    public static final VarHandle CACHED_LEVEL;
    public static final VarHandle HOLLOW_ENTITY_MAP;

    static {
        RENDERERS = ReflectionHelper.getFieldFromClass(EntityRenderDispatcher.class, "renderers", Map.class, false);
        CACHED_LEVEL = ReflectionHelper.getFieldFromClass(StoneStatueEntityRenderer.class, "cachedLevel", Level.class,
                false);
        HOLLOW_ENTITY_MAP = ReflectionHelper.getFieldFromClass(StoneStatueEntityRenderer.class, "hollowEntityMap",
                Map.class, false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearStatues);
    }

    // The renderer does the same, but only when the next statue is rendered
    private void clearStatues(UpdateableLevel.RenderEnginesUpdated event) {
        var renderers = (Map<?, ?>) RENDERERS.get(Minecraft.getInstance().getEntityRenderDispatcher());
        renderers.values().forEach(renderer -> {
            if (renderer instanceof StoneStatueEntityRenderer statueRenderer) {
                CACHED_LEVEL.set(statueRenderer, (Level) null);
                ((Map<?, ?>) HOLLOW_ENTITY_MAP.get(statueRenderer)).clear();
            }
        });
    }
}
