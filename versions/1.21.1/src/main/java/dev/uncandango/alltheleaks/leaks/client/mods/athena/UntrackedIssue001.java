package dev.uncandango.alltheleaks.leaks.client.mods.athena;

import dev.uncandango.alltheleaks.annotation.Issue;
import net.neoforged.fml.ModList;
import org.embeddedt.modernfix.core.ModernFixMixinPlugin;

@Issue(modId = "athena", versionRange = "[4.0.0,4.0.6)", mixins = "main.AthenaResourceLoaderMixin", description = "Clears the getter of `AthenaResourceLoader` after the resources are loaded, unless ModernFix loads the block models dynamically")
public class UntrackedIssue001 {
    public static boolean isModernFixDynResEnabled() {
        if (ModList.get().isLoaded("modernfix")) {
            return ModernFixMixinPlugin.instance.isOptionEnabled("perf.dynamic_resources.BlockModelShaperMixin");
        }
        return false;
    }
}
