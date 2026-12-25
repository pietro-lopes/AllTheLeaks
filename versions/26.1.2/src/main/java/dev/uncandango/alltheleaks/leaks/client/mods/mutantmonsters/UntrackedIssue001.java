package dev.uncandango.alltheleaks.leaks.client.mods.mutantmonsters;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import fuzs.mutantmonsters.common.client.animation.Animator;
import fuzs.mutantmonsters.common.client.model.MutantSkeletonModel;
import fuzs.mutantmonsters.common.client.renderer.entity.MutantSkeletonRenderer;
import fuzs.mutantmonsters.common.client.renderer.entity.state.AnimatedEntityRenderState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "mutantmonsters", versionRange = "[26.1.5,)", description = "Clears `Animator#renderState` of `MutantSkeletonModel` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle RENDERERS;
    public static final VarHandle ANIMATOR;

    static {
        RENDERERS = ReflectionHelper.getFieldFromClass(EntityRenderDispatcher.class, "renderers", Map.class, false);
        ANIMATOR = ReflectionHelper.getFieldFromClass(MutantSkeletonModel.class, "animator", Animator.class, false);
        // runtime integrity check
        ReflectionHelper.getClass(MutantSkeletonRenderer.class.getName());
        ReflectionHelper.getMethodFromClass(Animator.class, "update",
                MethodType.methodType(void.class, AnimatedEntityRenderState.class), false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearLastRenderState);
    }

    // The render state is set again before each animation
    private void clearLastRenderState(UpdateableLevel.RenderEnginesUpdated event) {
        var renderers = (Map<?, ?>) RENDERERS.get(Minecraft.getInstance().getEntityRenderDispatcher());
        renderers.values().forEach(renderer -> {
            if (renderer instanceof MutantSkeletonRenderer skeletonRenderer) {
                ((Animator) ANIMATOR.get(skeletonRenderer.getModel())).update(null);
            }
        });
    }
}
