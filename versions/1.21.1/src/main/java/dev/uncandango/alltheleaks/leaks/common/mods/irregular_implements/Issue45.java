package dev.uncandango.alltheleaks.leaks.common.mods.irregular_implements;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(issueId = "#45", modId = "irregular_implements", versionRange = "[1.0.0,1.6.1]", mixins = {
        "main.ChatDetectorBlockEntityMixin",
        "main.GlobalChatDetectorBlockEntityMixin" }, description = "Removes `ChatDetectorBlockEntity` and `GlobalChatDetectorBlockEntity` from their detector sets when their chunk unloads")
public class Issue45 {
}
