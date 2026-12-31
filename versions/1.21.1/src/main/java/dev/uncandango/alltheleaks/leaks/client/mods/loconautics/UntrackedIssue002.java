package dev.uncandango.alltheleaks.leaks.client.mods.loconautics;

import com.lycoris.loconautics.client.creativetab.JeiFold;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.plugins.ATLJeiPlugin;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.MethodType;

/** The mod sets it again when JEI lists its items */
@Issue(modId = "loconautics", versionRange = "[0.1.5BETA,)", extraModDep = "jei", extraModDepVersions = "*", config = "clearJeiPluginFields", configActivated = false, description = "Resets `JeiFold#refresh` when the JEI runtime becomes unavailable")
public class UntrackedIssue002 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(JeiFold.class, "refresh", Runnable.class, true);
        ReflectionHelper.getMethodFromClass(JeiFold.class, "onRefresh",
                MethodType.methodType(void.class, Runnable.class),
                true);
    }

    public UntrackedIssue002() {
        NeoForge.EVENT_BUS.addListener(this::onRuntimeUnavailable);
    }

    private void onRuntimeUnavailable(ATLJeiPlugin.RuntimeUnavailableEvent event) {
        JeiFold.onRefresh(() -> {
        });
    }
}
