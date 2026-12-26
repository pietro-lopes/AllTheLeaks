package dev.uncandango.alltheleaks.leaks.client.mods.dmr;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "dmr", versionRange = "[1.9.2,)", mixins = "main.DragonModelMixin", description = "Stores the values of the molang queries of `DragonModel` instead of lambdas that keep the last rendered dragon")
public class UntrackedIssue001 {
}
