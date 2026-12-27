package dev.uncandango.alltheleaks.fix.common.mods.additionalentityattributes;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "additionalentityattributes", versionRange = "*", mixinsToCancel = {
        "de.dafuqs.additionalentityattributes.mixin.common.BlockMixin" }, description = "Cancels the `BlockMixin` that keeps the last player that broke a block")
public class CancelBlockMixin {
}
