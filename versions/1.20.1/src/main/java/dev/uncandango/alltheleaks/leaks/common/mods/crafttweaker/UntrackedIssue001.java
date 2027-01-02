package dev.uncandango.alltheleaks.leaks.common.mods.crafttweaker;

import com.blamejared.crafttweaker.impl.helper.AccessibleServerElementsProvider;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.ReloadableServerResources;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.function.Supplier;

@Issue(modId = "crafttweaker", versionRange = "[14.0.1,)", description = "Clears the resources and registries of `AccessibleServerElementsProvider#INSTANCE` when the server stops, the next server sets its own")
public class UntrackedIssue001 {
    public static final VarHandle INSTANCE;

    static {
        INSTANCE = ReflectionHelper.getFieldFromClass(AccessibleServerElementsProvider.class, "INSTANCE",
                Supplier.class, true);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(AccessibleServerElementsProvider.class, "resources",
                MethodType.methodType(void.class, ReloadableServerResources.class), false);
        ReflectionHelper.getMethodFromClass(AccessibleServerElementsProvider.class, "registryAccess",
                MethodType.methodType(void.class, RegistryAccess.class), false);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearResources);
    }

    private void clearResources(ServerStoppedEvent event) {
        var provider = (AccessibleServerElementsProvider) ((Supplier<?>) INSTANCE.get()).get();
        provider.resources(null);
        provider.registryAccess(null);
    }
}
