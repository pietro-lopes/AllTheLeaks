package dev.uncandango.alltheleaks.leaks.client.mods.faunaengine;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.magister.liberanimalium.render.FaunaRenderer;
import net.magister.liberanimalium.render.SkeletonRenderer;
import net.magister.liberanimalium.render.gpu.GpuParticles;
import net.magister.liberanimalium.render.layer.StuckArrowLayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;

import java.lang.invoke.VarHandle;
import java.util.List;
import java.util.Map;

@Issue(modId = "faunaengine", versionRange = "[1.4,)", mixins = { "main.SkeletonRendererMixin",
        "main.accessor.FaunaRenderContextAccessor" }, description = "Clears the last rendered entity of `SkeletonRenderer` and `FaunaRenderer#memoEntity` on client level update, and when an entity leaves the level. "
                + "Clears `StuckArrowLayer#shown` and the level and particles of `GpuParticles#BATCHES` on client level update", suspects = "net.magister.liberanimalium.render.SkeletonRenderer#context")
public class UntrackedIssue001 {
    public static final VarHandle MEMO_ENTITY;
    public static final VarHandle SHOWN;
    public static final VarHandle BATCHES;
    public static final VarHandle BATCH_LEVEL;
    public static final VarHandle BATCH_PARTICLES;
    public static final VarHandle BATCH_ANCHOR;

    static {
        MEMO_ENTITY = ReflectionHelper.getFieldFromClass(FaunaRenderer.class, "memoEntity", Entity.class, true);
        SHOWN = ReflectionHelper.getFieldFromClass(StuckArrowLayer.class, "shown", Arrow.class, true);
        BATCHES = ReflectionHelper.getFieldFromClass(GpuParticles.class, "BATCHES", Map.class, true);
        var batch = ReflectionHelper.getClass("net.magister.liberanimalium.render.gpu.GpuParticles$Batch");
        var anchor = ReflectionHelper.getClass("net.magister.liberanimalium.render.gpu.GpuParticles$Anchor");
        BATCH_LEVEL = ReflectionHelper.getFieldFromClass(batch, "level", ClientLevel.class, false);
        BATCH_PARTICLES = ReflectionHelper.getFieldFromClass(batch, "particles", List.class, false);
        BATCH_ANCHOR = ReflectionHelper.getFieldFromClass(batch, "anchor", anchor, false);
        // runtime integrity check
        ReflectionHelper.getClass("net.magister.liberanimalium.render.SkeletonRenderer");
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearStatics);
        gameBus.addListener(this::clearRenderer);
    }

    private void clearStatics(UpdateableLevel.RenderEnginesUpdated event) {
        MEMO_ENTITY.set((Entity) null);
        SHOWN.set((Arrow) null);
        // The same as what a batch does when the first particle of another level is added
        for (var batch : ((Map<?, ?>) BATCHES.get()).values()) {
            if (BATCH_LEVEL.get(batch) == event.getLevel())
                continue;
            ((List<?>) BATCH_PARTICLES.get(batch)).clear();
            BATCH_ANCHOR.set(batch, null);
            BATCH_LEVEL.set(batch, null);
        }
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
