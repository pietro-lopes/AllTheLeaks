package dev.uncandango.alltheleaks.leaks.common.mods.pneumaticcraft;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "pneumaticcraft", versionRange = "[6.0.15,)", mixins = { "main.DroneEntityMixin",
        "main.ProgrammableControllerBlockEntityMixin",
        "main.AerialInterfaceBlockEntityMixin" }, description = "Unregisters drones from the event bus on `Entity#onRemovedFromWorld()`, and only keeps programmable controllers and aerial interfaces registered on server side")
public class UntrackedIssue001 {
}
