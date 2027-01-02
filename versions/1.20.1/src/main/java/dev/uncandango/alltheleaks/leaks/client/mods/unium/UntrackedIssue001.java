package dev.uncandango.alltheleaks.leaks.client.mods.unium;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;
import space.yuna.boost.BiomeZoomFast;

import java.lang.invoke.MethodType;

@Issue(modId = "unium", versionRange = "[1.1,)", description = "Calls `BiomeZoomFast#release()` on client level update, its cache keeps the stopped chunk builder threads and their level", suspects = "space.yuna.boost.BiomeZoomFast#FAST")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(BiomeZoomFast.class, "release", MethodType.methodType(void.class), true);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::releaseThreads);
    }

    private void releaseThreads(UpdateableLevel.RenderEnginesUpdated event) {
        // The threads that still run find their cache again
        BiomeZoomFast.release();
    }
}
