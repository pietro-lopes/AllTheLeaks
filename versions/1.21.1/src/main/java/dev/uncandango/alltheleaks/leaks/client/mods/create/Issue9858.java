package dev.uncandango.alltheleaks.leaks.client.mods.create;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(issueId = "#9858", modId = "create", versionRange = "[6.0.0,6.0.10]", mixins = { "main.VirtualRenderWorldMixin",
        "main.WrappedClientLevelMixin" }, description = "Posts the unload event of `VirtualRenderWorld` and `WrappedClientLevel` on client level update, so nothing else keeps them")
public class Issue9858 {
}
