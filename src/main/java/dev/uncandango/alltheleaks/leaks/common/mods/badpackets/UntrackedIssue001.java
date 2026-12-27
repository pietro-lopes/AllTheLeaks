package dev.uncandango.alltheleaks.leaks.common.mods.badpackets;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import lol.bai.badpackets.impl.registry.ChannelRegistry;
//? if <=1.20.1 {
/*import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;
*///?} else {
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
//?}

import java.lang.invoke.VarHandle;
import java.util.Set;

//? if <=1.20.1 {
/*@Issue(modId = "badpackets", versionRange = "[0.4.1,)", description = "Clears `ChannelRegistry#handlers` map on server stopped")
*///?} else {
@Issue(modId = "badpackets", versionRange = "[0.8.1,)", description = "Clears `ChannelRegistry#handlers` map on server stopped")
//?}
public class UntrackedIssue001 {
    public static final VarHandle HANDLERS;
    //? if <=1.20.1 {
    /*private static final ChannelRegistry REGISTRY = ChannelRegistry.C2S;
    *///?} else {
    private static final ChannelRegistry REGISTRY = ChannelRegistry.PLAY_C2S;
    //?}

    public UntrackedIssue001() {
        //? if <=1.20.1 {
        /*var gameBus = MinecraftForge.EVENT_BUS;
        *///?} else {
        var gameBus = NeoForge.EVENT_BUS;
        //?}
        gameBus.addListener(this::clearPacketsFromHandler);
    }

    static {
        HANDLERS = ReflectionHelper.getFieldFromClass(ChannelRegistry.class, "handlers", Set.class, false);
    }

    private void clearPacketsFromHandler(ServerStoppedEvent event) {
        ((Set) HANDLERS.get(REGISTRY)).clear();
    }
}
