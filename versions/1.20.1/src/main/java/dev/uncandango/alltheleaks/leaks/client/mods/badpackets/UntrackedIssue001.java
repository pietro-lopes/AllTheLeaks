package dev.uncandango.alltheleaks.leaks.client.mods.badpackets;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(modId = "badpackets", versionRange = "[0.4.1,)", description = "Removes the client packet handler from `ChannelRegistry#handlers` when the packet listener closes", mixins = "main.ClientPacketListenerMixin")
public class UntrackedIssue001 {
}
