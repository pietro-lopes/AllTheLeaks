package dev.uncandango.alltheleaks.leaks.common.mods.dynamictrees;

import com.ferreusveritas.dynamictrees.systems.poissondisc.UniversalPoissonDiscProvider;
import com.ferreusveritas.dynamictrees.worldgen.DynamicTreeFeature;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "dynamictrees", versionRange = "[1.20.1-1.4.11,)", description = "Clears `UniversalPoissonDiscProvider#providerMap` on server stopped")
public class UntrackedIssue001 {
    public static final VarHandle PROVIDER_MAP;

    static {
        PROVIDER_MAP = ReflectionHelper.getFieldFromClass(UniversalPoissonDiscProvider.class, "providerMap", Map.class,
                false);
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(DynamicTreeFeature.class, "DISC_PROVIDER",
                UniversalPoissonDiscProvider.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearProviders);
    }

    // The mod removes them when a level unloads. Chunks that changed until then are saved after that, which adds them
    // again
    private void clearProviders(ServerStoppedEvent event) {
        ((Map<?, ?>) PROVIDER_MAP.get(DynamicTreeFeature.DISC_PROVIDER)).clear();
    }
}
