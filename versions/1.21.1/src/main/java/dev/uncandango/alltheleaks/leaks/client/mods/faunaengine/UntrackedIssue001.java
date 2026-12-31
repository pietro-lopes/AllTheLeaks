package dev.uncandango.alltheleaks.leaks.client.mods.faunaengine;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.magister.liberanimalium.render.FaunaRenderer;
import net.magister.liberanimalium.render.SkeletonRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;

import java.lang.invoke.VarHandle;

@Issue(modId = "faunaengine", versionRange = "[1.4,)", mixins = { "main.SkeletonRendererMixin",
        "main.accessor.FaunaRenderContextAccessor" }, description = "Clears the last rendered entity of `SkeletonRenderer` and `FaunaRenderer#memoEntity` on client level update, and when an entity leaves the level", suspects = "net.magister.liberanimalium.render.SkeletonRenderer#context")
public class UntrackedIssue001 {
    public static final VarHandle MEMO_ENTITY;

    static {
        MEMO_ENTITY = ReflectionHelper.getFieldFromClass(FaunaRenderer.class, "memoEntity", Entity.class, true);
        // runtime integrity check
        ReflectionHelper.getClass("net.magister.liberanimalium.render.SkeletonRenderer");
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearMemo);
        gameBus.addListener(this::clearRenderer);
    }

    private void clearMemo(UpdateableLevel.RenderEnginesUpdated event) {
        MEMO_ENTITY.set((Entity) null);
    }

    // An entity also holds the last chunk that its body touched, which can be unloaded while the level stays
    private void clearRenderer(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide()
                && Minecraft.getInstance().getEntityRenderDispatcher()
                        .getRenderer(event.getEntity()) instanceof SkeletonRenderer<?> renderer) {
            ((UpdateableLevel<?>) renderer).atl$onClientLevelUpdated(null);
        }
    }
}
