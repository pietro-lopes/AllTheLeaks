package dev.uncandango.alltheleaks.leaks.client.mods.athena;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.fml.ModList;
import org.embeddedt.modernfix.core.ModernFixMixinPlugin;

import java.lang.invoke.MethodType;

@Issue(modId = "athena", versionRange = "[4.0.0,4.0.6)", mixins = "main.AthenaResourceLoaderMixin", description = "Clears the getter of `AthenaResourceLoader` after the resources are loaded, unless ModernFix loads the block models dynamically")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        if (ModList.get().isLoaded("modernfix")) {
            ReflectionHelper.getFieldFromClass(ModernFixMixinPlugin.class, "instance", ModernFixMixinPlugin.class,
                    true);
            ReflectionHelper.getMethodFromClass(ModernFixMixinPlugin.class, "isOptionEnabled",
                    MethodType.methodType(boolean.class, String.class), false);
        }
    }

    public static boolean isModernFixDynResEnabled() {
        if (ModList.get().isLoaded("modernfix")) {
            return ModernFixMixinPlugin.instance.isOptionEnabled("perf.dynamic_resources.BlockModelShaperMixin");
        }
        return false;
    }
}
