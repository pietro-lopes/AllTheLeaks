package dev.uncandango.alltheleaks.diag.common.mods.neruina;

import dev.uncandango.alltheleaks.annotation.Issue;

// Neruina only adds these in a dev run, to try itself out: every zombie throws on each tick, and the game crashes after ten
@Issue(modId = "neruina", versionRange = "*", devOnly = true, mixinsToCancel = {
        "com.bawnorton.neruina.mixin.test.CampfireBlockEntityMixin",
        "com.bawnorton.neruina.mixin.test.CompassItemMixin", "com.bawnorton.neruina.mixin.test.FarmBlockMixin",
        "com.bawnorton.neruina.mixin.test.ZombieMixin" }, description = "Cancels the mixins that Neruina tests itself with in a dev run")
public class CancelTestMixins {
}
