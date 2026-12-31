package dev.uncandango.alltheleaks.leaks.client.mods.smart_particles;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.VarHandle;
import java.util.Arrays;
import java.util.Set;

@Issue(modId = "smart_particles", versionRange = "[20.1.10-Forge,)", description = "Clears `ParticleEngine#spHeapParticles` and `ParticleEngine#spKeep` on client level update")
public class UntrackedIssue001 {
    // Fields that the mod adds with a mixin
    public static final VarHandle HEAP_PARTICLES;
    public static final VarHandle KEEP;

    static {
        HEAP_PARTICLES = ReflectionHelper.getFieldFromClass(ParticleEngine.class, "spHeapParticles", Particle[].class,
                false);
        KEEP = ReflectionHelper.getFieldFromClass(ParticleEngine.class, "spKeep", Set.class, false);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearParticles);
    }

    // The mod fills both again the next time that there are too many particles
    private void clearParticles(UpdateableLevel.RenderEnginesUpdated event) {
        var engine = Minecraft.getInstance().particleEngine;
        var particles = (Particle[]) HEAP_PARTICLES.get(engine);
        if (particles != null)
            Arrays.fill(particles, null);
        var keep = (Set<?>) KEEP.get(engine);
        if (keep != null)
            keep.clear();
    }
}
