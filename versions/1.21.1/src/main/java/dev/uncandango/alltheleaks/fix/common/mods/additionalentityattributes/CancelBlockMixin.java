package dev.uncandango.alltheleaks.fix.common.mods.additionalentityattributes;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "additionalentityattributes", versionRange = "*", mixinsToCancel = {
        "de.dafuqs.additionalentityattributes.mixin.common.BlockMixin" })
public class CancelBlockMixin {
}
