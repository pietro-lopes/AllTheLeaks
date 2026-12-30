package dev.uncandango.alltheleaks.leaks.client.mods.faunaengine;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.magister.liberanimalium.render.gpu.GpuParticles;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.List;
import java.util.Map;

@Issue(modId = "faunaengine", versionRange = "[1.4,)", description = "Clears the particles and the level of `GpuParticles#BATCHES` when the client level changes")
public class UntrackedIssue002 {
    public static final VarHandle BATCHES;
    public static final VarHandle PARTICLES;
    public static final VarHandle LEVEL;
    public static final VarHandle ANCHOR;

    static {
        var batch = ReflectionHelper.getPrivateClass(GpuParticles.class, GpuParticles.class.getName() + "$Batch");
        var anchor = ReflectionHelper.getPrivateClass(GpuParticles.class, GpuParticles.class.getName() + "$Anchor");
        BATCHES = ReflectionHelper.getFieldFromClass(GpuParticles.class, "BATCHES", Map.class, true);
        PARTICLES = ReflectionHelper.getFieldFromClass(batch, "particles", List.class, false);
        LEVEL = ReflectionHelper.getFieldFromClass(batch, "level", ClientLevel.class, false);
        ANCHOR = ReflectionHelper.getFieldFromClass(batch, "anchor", anchor, false);
    }

    public UntrackedIssue002() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::resetBatches);
    }

    // A batch does the same, but only when the next particle is added. It keeps its buffers
    @SuppressWarnings("unchecked")
    private void resetBatches(UpdateableLevel.RenderEnginesUpdated event) {
        for (Object batch : ((Map<?, ?>) BATCHES.get()).values()) {
            var particles = (List<? extends Particle>) PARTICLES.get(batch);
            particles.forEach(Particle::remove);
            particles.clear();
            LEVEL.set(batch, (ClientLevel) null);
            ANCHOR.set(batch, (Object) null);
        }
    }
}
