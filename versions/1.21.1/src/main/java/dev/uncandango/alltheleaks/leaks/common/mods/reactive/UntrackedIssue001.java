package dev.uncandango.alltheleaks.leaks.common.mods.reactive;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "reactive", versionRange = "[1.21.1-10.2.0,)", mixins = { "main.CrucibleBlockEntityMixin",
        "main.SymbolBlockEntityMixin" }, description = "Only registers `CrucibleBlockEntity` and `SymbolBlockEntity` to the event bus on server side, and unregisters `SymbolBlockEntity` when it is removed")
public class UntrackedIssue001 {
}
