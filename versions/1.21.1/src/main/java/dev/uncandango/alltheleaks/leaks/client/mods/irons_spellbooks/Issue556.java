package dev.uncandango.alltheleaks.leaks.client.mods.irons_spellbooks;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(issueId = "#556", modId = "irons_spellbooks", versionRange = "[1.21-3.4.5,1.21.1-4.0.0)", mixins = "main.SpellSelectionManagerMixin", description = "Uses the current client player in `SpellSelectionManager` instead of keeping the one it was created with")
public class Issue556 {
}
