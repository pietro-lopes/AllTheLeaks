package dev.uncandango.alltheleaks.leaks.client.mods.minecraft;

import com.mojang.blaze3d.vertex.UberGpuBuffer;
import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.chunk.SectionMesh;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.HashSet;
import java.util.Map;

@Issue(modId = "minecraft", versionRange = "[26.1.2]", description = "Removes chunk meshes of the previous level from the buffers of `SectionRenderDispatcher`")
public class UntrackedIssue003 {
    public static final VarHandle CHUNK_UBER_BUFFERS;
    public static final VarHandle VERTEX_BUFFER;
    public static final VarHandle INDEX_BUFFER;
    public static final VarHandle ALLOCATION_MAP;
    public static final VarHandle STAGED_ALLOCATIONS;

    static {
        CHUNK_UBER_BUFFERS = ReflectionHelper.getFieldFromClass(SectionRenderDispatcher.class, "chunkUberBuffers",
                Map.class, false);
        var sectionUberBuffers = ReflectionHelper
                .getClass("net.minecraft.client.renderer.chunk.SectionRenderDispatcher$SectionUberBuffers");
        VERTEX_BUFFER = ReflectionHelper.getFieldFromClass(sectionUberBuffers, "vertexBuffer", UberGpuBuffer.class,
                false);
        INDEX_BUFFER = ReflectionHelper.getFieldFromClass(sectionUberBuffers, "indexBuffer", UberGpuBuffer.class,
                false);
        ALLOCATION_MAP = ReflectionHelper.getFieldFromClass(UberGpuBuffer.class, "allocationMap", Map.class, false);
        STAGED_ALLOCATIONS = ReflectionHelper.getFieldFromClass(UberGpuBuffer.class, "stagedAllocations",
                Object2ObjectOpenHashMap.class, false);
    }

    public UntrackedIssue003() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::removeOldMeshes);
    }

    // A mesh that was waiting for its upload when the level changed is not released with its section.
    // The new sections are not compiled yet at this point, so every mesh still in the buffers is an old one.
    private void removeOldMeshes(UpdateableLevel.RenderEnginesUpdated event) {
        var dispatcher = Minecraft.getInstance().levelRenderer.getSectionRenderDispatcher();
        if (event.getLevel() == null || dispatcher == null)
            return;
        int removed = 0;
        dispatcher.lock();
        try {
            for (var buffers : ((Map<?, ?>) CHUNK_UBER_BUFFERS.get(dispatcher)).values()) {
                removed += removeAll((UberGpuBuffer<?>) VERTEX_BUFFER.get(buffers));
                removed += removeAll((UberGpuBuffer<?>) INDEX_BUFFER.get(buffers));
            }
        } finally {
            dispatcher.unlock();
        }
        if (removed > 0) {
            AllTheLeaks.LOGGER.debug("Removed {} chunk mesh allocations of the previous level", removed);
        }
    }

    @SuppressWarnings("unchecked")
    private static int removeAll(UberGpuBuffer<?> buffer) {
        if (buffer == null)
            return 0;
        var meshes = new HashSet<>(((Map<SectionMesh, ?>) ALLOCATION_MAP.get(buffer)).keySet());
        meshes.addAll(((Map<SectionMesh, ?>) STAGED_ALLOCATIONS.get(buffer)).keySet());
        meshes.forEach(((UberGpuBuffer<SectionMesh>) buffer)::removeAllocation);
        return meshes.size();
    }
}
