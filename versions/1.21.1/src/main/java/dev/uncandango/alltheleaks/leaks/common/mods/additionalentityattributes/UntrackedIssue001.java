package dev.uncandango.alltheleaks.leaks.common.mods.additionalentityattributes;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "additionalentityattributes", versionRange = "[2.0.0+1.21.1,)", mixins = {
        "main.ATLBlockMixin" }, description = "Replaces the `BlockMixin` of the mod with one that keeps the last player that broke a block weakly")
public class UntrackedIssue001 {
}
