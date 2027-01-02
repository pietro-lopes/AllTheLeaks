package dev.uncandango.alltheleaks.leaks.client.mods.mutantmonsters;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import fuzs.mutantmonsters.world.entity.AnimatedEntity;
import fuzs.mutantmonsters.client.animation.Animator;
import fuzs.mutantmonsters.client.model.MutantSkeletonModel;
import fuzs.mutantmonsters.client.renderer.entity.MutantSkeletonRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "mutantmonsters", versionRange = "[21.1.0,)", description = "Clears `Animator#animEntity` of `MutantSkeletonModel` when the client level changes", suspects = {
        "fuzs.mutantmonsters.client.animation.Animator#animEntity",
        "fuzs.mutantmonsters.client.model.MutantSkeletonModel#animator" })
public class UntrackedIssue001 {
    public static final VarHandle ANIMATOR;
    public static final VarHandle RENDERERS;

    static {
        RENDERERS = ReflectionHelper.getFieldFromClass(EntityRenderDispatcher.class, "renderers", Map.class, false);
        ANIMATOR = ReflectionHelper.getFieldFromClass(MutantSkeletonModel.class, "animator", Animator.class, false);
        // runtime integrity check
        ReflectionHelper.getClass(MutantSkeletonRenderer.class.getName());
        ReflectionHelper.getMethodFromClass(Animator.class, "update",
                MethodType.methodType(void.class, AnimatedEntity.class, float.class), false);
    }

    public UntrackedIssue001() {
        NeoForge.EVENT_BUS.addListener(this::clearLastEntity);
    }

    // The entity is set again before each animation
    private void clearLastEntity(UpdateableLevel.RenderEnginesUpdated event) {
        for (var renderer : ((Map<?, ?>) RENDERERS.get(Minecraft.getInstance().getEntityRenderDispatcher())).values()) {
            if (renderer instanceof MutantSkeletonRenderer skeletonRenderer)
                ((Animator) ANIMATOR.get(skeletonRenderer.getModel())).update(null, 0);
        }
    }
}
