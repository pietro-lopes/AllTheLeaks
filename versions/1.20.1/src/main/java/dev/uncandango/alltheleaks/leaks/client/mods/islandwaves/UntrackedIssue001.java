package dev.uncandango.alltheleaks.leaks.client.mods.islandwaves;

import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;

@Issue(modId = "islandwaves", versionRange = "[0.1.17,)", description = "Clears `IslandWaves#coast` and `IslandWaves#coming` on client level update. The mod only does it when it renders waves in another level", suspects = "cozy.Coast#level")
public class UntrackedIssue001 {
    public static final Class<?> FORGE_CLIENT;
    public static final VarHandle LOADER;
    public static final VarHandle WAVES;
    public static final VarHandle COAST;
    public static final MethodHandle DROP;

    static {
        FORGE_CLIENT = ReflectionHelper.getClass("cozy.ForgeClient");
        var waves = ReflectionHelper.getClass("cozy.IslandWaves");
        LOADER = ReflectionHelper.getFieldFromClass(waves, "loader",
                ReflectionHelper.getClass("cozy.IslandWaves$Loader"), true);
        WAVES = ReflectionHelper.getFieldFromClass(FORGE_CLIENT, "waves", waves, false);
        COAST = ReflectionHelper.getFieldFromClass(waves, "coast", ReflectionHelper.getClass("cozy.Coast"), false);
        // Closes and clears the coast that is still being read
        DROP = ReflectionHelper.getMethodFromClass(waves, "drop", MethodType.methodType(void.class), false);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearCoast);
    }

    // The same as the mod does in render when the level is another one
    private void clearCoast(UpdateableLevel.RenderEnginesUpdated event) {
        var loader = (Object) LOADER.get();
        if (!FORGE_CLIENT.isInstance(loader))
            return;
        var waves = (Object) WAVES.get(loader);
        if (waves == null)
            return;
        COAST.set(waves, (Object) null);
        try {
            DROP.invoke(waves);
        } catch (Throwable e) {
            AllTheLeaks.LOGGER.error("Failed to clear the coast of Island Wave", e);
        }
    }
}
