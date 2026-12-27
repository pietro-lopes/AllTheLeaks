package dev.uncandango.alltheleaks.leaks.client.mods.emi_loot;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "emi_loot", versionRange = "[0.7.2,)", mixins = {
        "main.EmiLootEntityEmiStackMixin" }, description = "Recreates entities at `EntityEmiStack` on client level update")
public class UntrackedIssue001 {
}
