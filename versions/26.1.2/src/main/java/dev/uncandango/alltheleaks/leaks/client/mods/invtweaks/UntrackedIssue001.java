package dev.uncandango.alltheleaks.leaks.client.mods.invtweaks;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.plugins.ATLJeiPlugin;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import invtweaks.events.ClientEvents;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.MethodType;
import java.util.function.BooleanSupplier;

/** The mod sets it again when JEI starts */
@Issue(modId = "invtweaks", versionRange = "[26.1.2-1.4.0,)", extraModDep = "jei", extraModDepVersions = "*", config = "clearJeiPluginFields", configActivated = false, description = "Resets `ClientEvents#isJEIKeyboardActive` when the JEI runtime becomes unavailable")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(ClientEvents.class, "setJEIKeyboardActiveFn",
                MethodType.methodType(void.class, BooleanSupplier.class), true);
    }

    public UntrackedIssue001() {
        NeoForge.EVENT_BUS.addListener(this::onRuntimeUnavailable);
    }

    private void onRuntimeUnavailable(ATLJeiPlugin.RuntimeUnavailableEvent event) {
        ClientEvents.setJEIKeyboardActiveFn(() -> false);
    }
}
