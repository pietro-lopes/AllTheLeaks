package dev.uncandango.alltheleaks.leaks.common.mods.curios;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "curios", issueId = "22", versionRange = "[9.0.6,)", mixins = "main.CuriosEventHandlerMixin", description = "Stops `CuriosEventHandler#playerClone()` from reviving the old player")
public class Issue22 {
}
