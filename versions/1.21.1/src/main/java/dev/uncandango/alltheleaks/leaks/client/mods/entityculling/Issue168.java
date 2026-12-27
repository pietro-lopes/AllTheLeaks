package dev.uncandango.alltheleaks.leaks.client.mods.entityculling;

import dev.uncandango.alltheleaks.annotation.Issue;

// fixed on 1.7.0
@Issue(modId = "entityculling", versionRange = "(,1.6.7]", mixins = "main.CullTaskMixin", description = "Stops the loop of `CullTask#cullEntities()` when it gets a null entity")
public class Issue168 {
}
