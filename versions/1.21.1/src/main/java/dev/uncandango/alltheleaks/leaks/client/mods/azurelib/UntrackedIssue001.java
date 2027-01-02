package dev.uncandango.alltheleaks.leaks.client.mods.azurelib;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import mod.azure.azurelib.common.animation.molang.AzMolangQueryContext;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.MethodType;

@Issue(modId = "azurelib", versionRange = "[3.1.16,)", mixins = { "main.AzAnimationContextMixin",
        "main.AzRendererPipelineContextMixin" }, description = "Clears what was animated and rendered last when the client level changes, it is set again before each animation", suspects = {
                "mod.azure.azurelib.common.animation.AzAnimator#currentContext",
                "mod.azure.azurelib.common.animation.AzAnimator#contextCache",
                "mod.azure.azurelib.common.animation.AzAnimator#animationControllerContainer",
                "mod.azure.azurelib.common.animation.cache.AzBakedAnimationCache#bakedAnimations",
                "mod.azure.azurelib.common.animation.controller.keyframe.AzKeyframeExecutor#ANIM_TIME_REF",
                "mod.azure.azurelib.common.animation.controller.keyframe.AzKeyframeTransitioner#ANIM_TIME_REF",
                "mod.azure.azurelib.common.animation.molang.AzMolangQueryContext#entity",
                "mod.azure.azurelib.common.animation.molang.AzMolangQueryContext#livingEntity",
                "mod.azure.azurelib.common.render.entity.AzEntityRenderer#rendererPipeline",
                "mod.azure.azurelib.core.molang.MolangParser#EXPRESSION_CACHE",
                "mod.azure.azurelib.core.molang.MolangParser#VARIABLES" })
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(AzMolangQueryContext.class, "INSTANCE", AzMolangQueryContext.class, true);
        ReflectionHelper.getMethodFromClass(AzMolangQueryContext.class, "bind",
                MethodType.methodType(void.class, Entity.class, float.class), false);
    }

    public UntrackedIssue001() {
        NeoForge.EVENT_BUS.addListener(this::clearLastEntity);
    }

    private void clearLastEntity(UpdateableLevel.RenderEnginesUpdated event) {
        AzMolangQueryContext.INSTANCE.bind(null, 0);
    }
}
