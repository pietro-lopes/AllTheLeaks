package dev.uncandango.alltheleaks.leaks.common.mods.bclib;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;
import org.betterx.bclib.api.v2.dataexchange.ConnectorServerside;
import org.betterx.bclib.api.v2.dataexchange.DataExchangeAPI;
import org.betterx.bclib.api.v2.dataexchange.handler.DataExchange;

import java.lang.invoke.VarHandle;

@Issue(modId = "bclib", versionRange = "[20.0.1,)", description = "Clears `ConnectorServerside#server` when the server stops")
public class UntrackedIssue001 {
    public static final VarHandle INSTANCE;
    public static final VarHandle CONNECTOR;
    public static final VarHandle SERVER;

    static {
        INSTANCE = ReflectionHelper.getFieldFromClass(DataExchange.class, "instance", DataExchangeAPI.class, true);
        CONNECTOR = ReflectionHelper.getFieldFromClass(DataExchange.class, "server", ConnectorServerside.class, false);
        SERVER = ReflectionHelper.getFieldFromClass(ConnectorServerside.class, "server", MinecraftServer.class, false);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearServer);
    }

    private void clearServer(ServerStoppedEvent event) {
        var api = (DataExchangeAPI) INSTANCE.get();
        if (api == null)
            return;
        var connector = (ConnectorServerside) CONNECTOR.get(api);
        if (connector != null)
            SERVER.set(connector, (MinecraftServer) null);
    }
}
