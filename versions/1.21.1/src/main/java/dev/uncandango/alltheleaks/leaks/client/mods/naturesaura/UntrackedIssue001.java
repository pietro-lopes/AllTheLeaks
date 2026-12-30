package dev.uncandango.alltheleaks.leaks.client.mods.naturesaura;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "naturesaura", versionRange = "[41.6,)", mixins = "main.AnimalSpawnerCategoryMixin", description = "Clears `AnimalSpawnerCategory#entityCache` when the client level changes")
public class UntrackedIssue001 {
}
