package dev.uncandango.alltheleaks.leaks.client.mods.ae2wtlib;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "ae2wtlib", versionRange = "[15.2.3,)", mixins = { "main.AE2wtlibForgeMixin",
        "main.AE2WTLibCreativeTabMixin",
        "main.AE2WTLibCreativeTabMixin$AE2wtlibAccessor" }, description = "Clears `AE2WTLibCreativeTab#items` before adding items")
public class UntrackedIssue002 {
}
