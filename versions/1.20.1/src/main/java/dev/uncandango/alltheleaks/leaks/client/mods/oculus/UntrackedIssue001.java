package dev.uncandango.alltheleaks.leaks.client.mods.oculus;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import net.minecraftforge.common.MinecraftForge;

@Issue(modId = "oculus", versionRange = "[1.8.14,)", description = "Clears the programs of a destroyed pipeline in `IrisFlwPrograms` on level update")
public class UntrackedIssue001 {
    private static final Class<?> PROGRAMS = ReflectionHelper
            .getClass("net.irisshaders.iris.compat.flywheel.IrisFlwPrograms");
    private static final Class<?> MANAGER = ReflectionHelper.getClass("net.irisshaders.iris.pipeline.PipelineManager");
    private static final VarHandle OWNER = ReflectionHelper.getFieldFromClass(PROGRAMS, "owner",
            ReflectionHelper.getClass("net.irisshaders.iris.pipeline.IrisRenderingPipeline"), true);
    private static final MethodHandle CLEAR = ReflectionHelper.getMethodFromClass(PROGRAMS, "clear",
            MethodType.methodType(void.class), true);
    private static final MethodHandle PIPELINE_MANAGER = ReflectionHelper.getMethodFromClass(
            ReflectionHelper.getClass("net.irisshaders.iris.Iris"), "getPipelineManager",
            MethodType.methodType(MANAGER), true);
    private static final MethodHandle PIPELINE = ReflectionHelper.getMethodFromClass(MANAGER, "getPipelineNullable",
            MethodType.methodType(ReflectionHelper.getClass("net.irisshaders.iris.pipeline.WorldRenderingPipeline")),
            false);

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearPrograms);
    }

    private void clearPrograms(UpdateableLevel.RenderEnginesUpdated event) {
        var owner = (Object) OWNER.get();
        if (owner == null)
            return;
        try {
            // The programs of the pipeline in use are still needed
            if ((Object) PIPELINE.invoke((Object) PIPELINE_MANAGER.invoke()) == owner)
                return;
            CLEAR.invoke();
            OWNER.set((Object) null);
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }
}
