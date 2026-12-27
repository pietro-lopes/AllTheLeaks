package dev.uncandango.alltheleaks.leaks.client.mods.pneumaticcraft;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "pneumaticcraft", versionRange = "[8.0.3,)", mixins = { "main.ProgrammableControllerBlockEntityMixin",
        "main.AerialInterfaceBlockEntityMixin" }, description = "Only registers `ProgrammableControllerBlockEntity` and `AerialInterfaceBlockEntity` to the event bus on server side")
public class UntrackedIssue002 {

}
