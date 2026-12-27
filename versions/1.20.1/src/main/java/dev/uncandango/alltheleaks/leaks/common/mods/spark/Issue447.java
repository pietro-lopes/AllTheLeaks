package dev.uncandango.alltheleaks.leaks.common.mods.spark;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "spark", versionRange = "*", issueId = "#447", mixins = "main.ForgeServerSparkPluginMixin", description = "Clears `ForgeServerSparkPlugin#server/platform` when the plugin is disabled")
public class Issue447 {
}
