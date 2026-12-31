package dev.uncandango.alltheleaks.leaks.common.mods.minecraft;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "minecraft", versionRange = "[1.20.1]", mixins = "main.CommandEntryMixin",
        description = "Restores the source of `CommandFunction$CommandEntry#parse` after the command ran, every command of a function keeps the last player or entity who ran it",
        suspects = "net.minecraft.commands.CommandFunction$CommandEntry#parse")
public class UntrackedIssue005 {
}
