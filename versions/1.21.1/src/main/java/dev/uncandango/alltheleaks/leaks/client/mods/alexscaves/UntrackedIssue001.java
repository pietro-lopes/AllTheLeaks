package dev.uncandango.alltheleaks.leaks.client.mods.alexscaves;

import com.github.alexmodguy.alexscaves.client.render.entity.TeletorRenderer;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "alexscaves", versionRange = "[2.0.3,)", description = "Clears `TeletorRenderer#lightningRenderMap` when the client level changes, its lightning holds the entities")
public class UntrackedIssue001 {
    public static final VarHandle LIGHTNING_RENDER_MAP;
    public static final VarHandle RENDERERS;

    static {
        RENDERERS = ReflectionHelper.getFieldFromClass(EntityRenderDispatcher.class, "renderers", Map.class, false);
        LIGHTNING_RENDER_MAP = ReflectionHelper.getFieldFromClass(TeletorRenderer.class, "lightningRenderMap",
                Map.class, false);
    }

    public UntrackedIssue001() {
        NeoForge.EVENT_BUS.addListener(this::clearLightning);
    }

    private void clearLightning(UpdateableLevel.RenderEnginesUpdated event) {
        for (var renderer : ((Map<?, ?>) RENDERERS.get(Minecraft.getInstance().getEntityRenderDispatcher())).values()) {
            if (renderer instanceof TeletorRenderer teletorRenderer)
                ((Map<?, ?>) LIGHTNING_RENDER_MAP.get(teletorRenderer)).clear();
        }
    }
}
