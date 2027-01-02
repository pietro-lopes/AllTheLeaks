package dev.uncandango.alltheleaks.leaks.client.mods.create;

import dev.uncandango.alltheleaks.annotation.Issue;

@Issue(issueId = "#9858", modId = "create", versionRange = "[6.0.0,6.0.10]", mixins = { "main.VirtualRenderWorldMixin",
        "main.WrappedClientLevelMixin" }, description = "Posts the unload event of `VirtualRenderWorld` and `WrappedClientLevel` on client level update, so nothing else keeps them", suspects = {
                "com.simibubi.create.content.redstone.link.RedstoneLinkNetworkHandler#connections",
                "com.simibubi.create.content.kinetics.TorquePropagator#networks",
                "com.hlysine.create_connected.content.redstonelinkwildcard.LinkWildcardNetworkHandler#receiver_connections",
                "com.hlysine.create_connected.content.redstonelinkwildcard.LinkWildcardNetworkHandler#transmitter_connections",
                "moth.boxxed.panels.api.network.ModulesNetworkManager#ALL",
                "com.drmangotea.tfmg.content.electricity.base.ElectricNetworkManager#networks" }, through = "net.createmod.catnip.levelWrappers.WrappedClientLevel")
public class Issue9858 {
}
