package dev.uncandango.alltheleaks.leaks.common.mods.lostcities;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import mcjty.lostcities.setup.Registration;
import mcjty.lostcities.worldgen.LostCityFeature;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.registries.RegistryObject;

import java.lang.invoke.MethodType;

@Issue(modId = "lostcities", versionRange = "[1.20-7.5.13,)", description = "Clears `LostCityFeature#dimensionInfo` on server stopped. The mod only does it when the next city is generated", suspects = "mcjty.lostcities.worldgen.LostCityFeature#dimensionInfo")
public class UntrackedIssue002 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(Registration.class, "LOSTCITY_FEATURE", RegistryObject.class, true);
        ReflectionHelper.getMethodFromClass(LostCityFeature.class, "cleanUp", MethodType.methodType(void.class), false);
    }

    public UntrackedIssue002() {
        MinecraftForge.EVENT_BUS.addListener(this::cleanUp);
    }

    private void cleanUp(ServerStoppedEvent event) {
        Registration.LOSTCITY_FEATURE.get().cleanUp();
    }
}
