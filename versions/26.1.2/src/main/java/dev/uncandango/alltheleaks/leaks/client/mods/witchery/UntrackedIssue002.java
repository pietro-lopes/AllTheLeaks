package dev.uncandango.alltheleaks.leaks.client.mods.witchery;

import dev.sterner.witchery.client.renderer.entity.mirror_demon.MirrorDemonEntityRenderer;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "witchery", versionRange = "[0.6.5,)", description = "Clears `MirrorDemonEntityRenderer#fakeEntities` when the client level changes")
public class UntrackedIssue002 {
    public static final VarHandle RENDERERS;
    public static final VarHandle FAKE_ENTITIES;

    static {
        RENDERERS = ReflectionHelper.getFieldFromClass(EntityRenderDispatcher.class, "renderers", Map.class, false);
        FAKE_ENTITIES = ReflectionHelper.getFieldFromClass(MirrorDemonEntityRenderer.class, "fakeEntities", Map.class,
                false);
    }

    public UntrackedIssue002() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearFakeEntities);
    }

    // The fake players are created again when their demon is rendered
    private void clearFakeEntities(UpdateableLevel.RenderEnginesUpdated event) {
        var renderers = (Map<?, ?>) RENDERERS.get(Minecraft.getInstance().getEntityRenderDispatcher());
        renderers.values().forEach(renderer -> {
            if (renderer instanceof MirrorDemonEntityRenderer demonRenderer) {
                ((Map<?, ?>) FAKE_ENTITIES.get(demonRenderer)).clear();
            }
        });
    }
}
