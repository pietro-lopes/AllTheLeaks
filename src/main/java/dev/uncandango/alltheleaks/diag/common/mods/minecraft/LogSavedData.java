package dev.uncandango.alltheleaks.diag.common.mods.minecraft;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "minecraft", issueId = "Log Saved Data", versionRange = "[1.20.1,)", mixins = { "main.SavedDataMixin" }, description = "Logs the name of the file when a saved data fails to be written")
public class LogSavedData {
}
