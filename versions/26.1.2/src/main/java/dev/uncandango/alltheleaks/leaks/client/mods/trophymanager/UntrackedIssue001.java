package dev.uncandango.alltheleaks.leaks.client.mods.trophymanager;

import com.google.common.collect.MapMaker;
import cy.jdkdigital.trophymanager.client.render.item.TrophyBlockItemRenderer;
import cy.jdkdigital.trophymanager.common.blockentity.TrophyBlockEntity;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.Collections;
import java.util.Set;

@Issue(modId = "trophymanager", versionRange = "[26.1.2-3.1.0,)", mixins = "main.TrophyBlockItemRendererMixin", description = "Clears the level and the entity of `TrophyBlockItemRenderer#scratch` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle SCRATCH;
    public static final VarHandle RESOLVED_ENTITY;

    static {
        SCRATCH = ReflectionHelper.getFieldFromClass(TrophyBlockItemRenderer.class, "scratch", TrophyBlockEntity.class,
                false);
        RESOLVED_ENTITY = ReflectionHelper.getFieldFromClass(TrophyBlockEntity.class, "resolvedEntity", Entity.class,
                false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearScratch);
    }

    // Used by the mixin. It is a separate class so the mixin still works when a check above fails
    public static class Renderers {
        // The item models have their own renderers. They are baked in other threads
        private static final Set<TrophyBlockItemRenderer> RENDERERS = Collections
                .newSetFromMap(new MapMaker().weakKeys().makeMap());

        public static void add(TrophyBlockItemRenderer renderer) {
            RENDERERS.add(renderer);
        }
    }

    // Both are set again each time a trophy is rendered
    private void clearScratch(UpdateableLevel.RenderEnginesUpdated event) {
        Renderers.RENDERERS.forEach(renderer -> {
            var scratch = (TrophyBlockEntity) SCRATCH.get(renderer);
            scratch.setLevel(null);
            RESOLVED_ENTITY.set(scratch, (Entity) null);
        });
    }
}
