package dev.uncandango.alltheleaks.leaks.common.mods.voicechat;

import de.maxhenkel.voicechat.intercompatibility.CommonCompatibilityManager;
import de.maxhenkel.voicechat.net.Channel;
import de.maxhenkel.voicechat.net.NetManager;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import java.lang.invoke.MethodType;

@Issue(modId = "voicechat", versionRange = "[1.21.1-2.5.31,)", description = "Removes the listeners of the old voice chat server from the channels of `NetManager` when the server stops", suspects = {
        "de.maxhenkel.voicechat.net.Channel#serverListener",
        "de.maxhenkel.voicechat.net.ClientServerChannel#serverListener",
        "de.maxhenkel.voicechat.net.NetManager#updateStateChannel",
        "de.maxhenkel.voicechat.net.NetManager#joinGroupChannel",
        "de.maxhenkel.voicechat.net.NetManager#createGroupChannel",
        "de.maxhenkel.voicechat.net.NetManager#leaveGroupChannel",
        "de.maxhenkel.voicechat.net.NeoForgeNetManager#updateStateChannel",
        "de.maxhenkel.voicechat.net.NeoForgeNetManager#joinGroupChannel",
        "de.maxhenkel.voicechat.net.NeoForgeNetManager#createGroupChannel",
        "de.maxhenkel.voicechat.net.NeoForgeNetManager#leaveGroupChannel",
        "de.maxhenkel.voicechat.net.NeoForgeNetManager#packets",
        "de.maxhenkel.voicechat.net.NeoForgeNetManager$$Lambda#arg$4" }, through = "de.maxhenkel.voicechat.voice.server.Server")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(CommonCompatibilityManager.class, "INSTANCE",
                CommonCompatibilityManager.class,
                true);
        ReflectionHelper.getMethodFromClass(CommonCompatibilityManager.class, "getNetManager",
                MethodType.methodType(NetManager.class), false);
        ReflectionHelper.getFieldFromClass(NetManager.class, "updateStateChannel", Channel.class, false);
        ReflectionHelper.getFieldFromClass(NetManager.class, "joinGroupChannel", Channel.class, false);
        ReflectionHelper.getFieldFromClass(NetManager.class, "createGroupChannel", Channel.class, false);
        ReflectionHelper.getFieldFromClass(NetManager.class, "leaveGroupChannel", Channel.class, false);
        ReflectionHelper.getMethodFromClass(Channel.class, "setServerListener",
                MethodType.methodType(void.class, NetManager.ServerReceiver.class), false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::removeListeners);
    }

    // The next voice chat server sets them again when it is created
    private void removeListeners(ServerStoppedEvent event) {
        var channels = CommonCompatibilityManager.INSTANCE.getNetManager();
        channels.updateStateChannel.setServerListener(null);
        channels.joinGroupChannel.setServerListener(null);
        channels.createGroupChannel.setServerListener(null);
        channels.leaveGroupChannel.setServerListener(null);
    }
}
