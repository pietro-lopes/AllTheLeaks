package dev.uncandango.alltheleaks.fix.common.mods.cyclopscore;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "cyclopscore", versionRange = "*", mixins = {
        "main.FluidHandlerItemCapacityMixin" }, description = "Stops `FluidHandlerItemCapacity#getCapacity()` from adding an empty tag to stacks without one")
public class FixCapabilityTags {
}
