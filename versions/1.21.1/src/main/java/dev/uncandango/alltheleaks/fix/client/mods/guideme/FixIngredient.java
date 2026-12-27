package dev.uncandango.alltheleaks.fix.client.mods.guideme;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "guideme", mixins = "main.LytSlotMixin", versionRange = "*", description = "Copies the ingredient stacks in `LytSlot` so the cached ones are not modified")
public class FixIngredient {
}
