package dev.uncandango.alltheleaks.fix.client.mods.patchouli;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "patchouli", mixins = "main.GuiBookEntryMixin", versionRange = "*", description = "Copies the ingredient stacks in `GuiBookEntry#renderIngredient()` so the cached ones are not modified")
public class FixModifyItemStack {
}
