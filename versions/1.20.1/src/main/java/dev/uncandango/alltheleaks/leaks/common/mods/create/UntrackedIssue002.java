package dev.uncandango.alltheleaks.leaks.common.mods.create;

import com.simibubi.create.content.kinetics.deployer.DeployerFakePlayer;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.core.accessor.ConnectionAccessor;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.network.Connection;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;

import java.lang.invoke.VarHandle;

@Issue(modId = "create", versionRange = "[0.5.1.c,)", mixins = "accessor.ConnectionAccessor", description = "Clears the packet listener of `DeployerFakePlayer#NETWORK_MANAGER` on server stop")
public class UntrackedIssue002 {
    public static final VarHandle NETWORK_MANAGER;

    static {
        NETWORK_MANAGER = ReflectionHelper.getFieldFromClass(DeployerFakePlayer.class, "NETWORK_MANAGER",
                Connection.class, true);
    }

    public UntrackedIssue002() {
        MinecraftForge.EVENT_BUS.addListener(this::clearFakePlayer);
    }

    private void clearFakePlayer(ServerStoppedEvent event) {
        ((ConnectionAccessor) (Connection) NETWORK_MANAGER.get()).setPacketListener(null);
    }
}
