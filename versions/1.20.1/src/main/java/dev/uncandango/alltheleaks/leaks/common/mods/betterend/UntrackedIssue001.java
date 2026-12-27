package dev.uncandango.alltheleaks.leaks.common.mods.betterend;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import java.lang.invoke.VarHandle;
import java.util.function.Consumer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;

@Issue(modId = "betterend", versionRange = "[4.0.11,)", description = "Clears the function of `OreLayerFeature#NOISE` when the server stops, it holds the last world generation region")
public class UntrackedIssue001 {
    private static final VarHandle NOISE = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("org.betterx.betterend.world.features.terrain.OreLayerFeature"), "NOISE",
            ReflectionHelper.getClass("org.betterx.bclib.sdf.operator.SDFCoordModify"), true);
    private static final VarHandle FUNCTION = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("org.betterx.bclib.sdf.operator.SDFCoordModify"), "function", Consumer.class,
            false);

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearFunction);
    }

    // It is set again each time the feature is placed
    private void clearFunction(ServerStoppedEvent event) {
        FUNCTION.set((Object) NOISE.get(), (Consumer<?>) null);
    }
}
