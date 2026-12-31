package dev.uncandango.alltheleaks.leaks.client.mods.mekanism;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import mekanism.common.lib.transmitter.TransmitterNetworkRegistry;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.MethodType;

@Issue(modId = "mekanism", versionRange = "[10.4.0,)", description = "Clears `TransmitterNetworkRegistry#clientNetworks` on client level update. The mod only does it when the player leaves the world", suspects = {
        "mekanism.common.lib.transmitter.TransmitterNetworkRegistry#clientNetworks",
        "mekanism.common.tile.transmitter.TileEntityTransmitter#transmitter" })
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(TransmitterNetworkRegistry.class, "getInstance",
                MethodType.methodType(TransmitterNetworkRegistry.class), true);
        ReflectionHelper.getMethodFromClass(TransmitterNetworkRegistry.class, "clearClientNetworks",
                MethodType.methodType(void.class), false);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearNetworks);
    }

    private void clearNetworks(UpdateableLevel.RenderEnginesUpdated event) {
        TransmitterNetworkRegistry.getInstance().clearClientNetworks();
    }
}
