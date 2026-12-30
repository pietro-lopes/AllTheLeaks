package dev.uncandango.alltheleaks.leaks.client.mods.touhou_little_maid;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "touhou_little_maid", versionRange = "[1.5.3-forge,)", mixins = "main.GeoReplacedEntityRendererMixin", description = "Clears `GeoReplacedEntityRenderer#currentAnimatable` when the client level changes")
public class UntrackedIssue002 {
}
