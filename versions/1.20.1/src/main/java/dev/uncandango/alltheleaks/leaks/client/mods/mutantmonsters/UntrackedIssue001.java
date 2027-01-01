package dev.uncandango.alltheleaks.leaks.client.mods.mutantmonsters;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import fuzs.mutantmonsters.animation.AnimatedEntity;
import fuzs.mutantmonsters.client.animation.Animator;
import fuzs.mutantmonsters.client.model.MutantSkeletonModel;
import fuzs.mutantmonsters.client.renderer.entity.MutantSkeletonRenderer;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;

@Issue(modId = "mutantmonsters", versionRange = "[8.0.0,)", description = "Clears `Animator#animEntity` of `MutantSkeletonModel` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle ANIMATOR;

    static {
        ANIMATOR = ReflectionHelper.getFieldFromClass(MutantSkeletonModel.class, "animator", Animator.class, false);
        // runtime integrity check
        ReflectionHelper.getClass(MutantSkeletonRenderer.class.getName());
        ReflectionHelper.getMethodFromClass(Animator.class, "update",
                MethodType.methodType(void.class, AnimatedEntity.class, float.class), false);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearLastEntity);
    }

    // The entity is set again before each animation
    private void clearLastEntity(UpdateableLevel.RenderEnginesUpdated event) {
        for (var renderer : Minecraft.getInstance().getEntityRenderDispatcher().renderers.values()) {
            if (renderer instanceof MutantSkeletonRenderer skeletonRenderer)
                ((Animator) ANIMATOR.get(skeletonRenderer.getModel())).update(null, 0);
        }
    }
}
