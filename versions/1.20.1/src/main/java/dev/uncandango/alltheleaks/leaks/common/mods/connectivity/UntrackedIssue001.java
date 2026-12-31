package dev.uncandango.alltheleaks.leaks.common.mods.connectivity;

import com.connectivity.networkstats.NetworkStatGatherer;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.LeakCheck;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;

import java.lang.invoke.VarHandle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Issue(modId = "connectivity", versionRange = "[1.20.1-7.7,)", onLeakCheck = true, description = "Clears the largest packets of the last minutes in `NetworkStatGatherer#minuteData` and `NetworkStatGatherer#connectionPacketData` on server stopped and before checking for leaks")
public class UntrackedIssue001 {
    public static final VarHandle MINUTEDATA;
    public static final VarHandle RECORDINGDURATION;
    public static final VarHandle CONNECTIONPACKETDATA;

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::onServerStopped);
        LeakCheck.before(this::clearPacketData);
    }

    private void onServerStopped(ServerStoppedEvent event) {
        clearPacketData();
    }

    private void clearPacketData() {
        MINUTEDATA.set(new ArrayList<>(Arrays.asList(new ConcurrentHashMap[(int) RECORDINGDURATION.get()])));
        ((Map<?, ?>) CONNECTIONPACKETDATA.get()).clear();
    }

    static {
        MINUTEDATA = ReflectionHelper.getFieldFromClass(NetworkStatGatherer.class, "minuteData", List.class, true);
        RECORDINGDURATION = ReflectionHelper.getFieldFromClass(NetworkStatGatherer.class, "recordingDuration",
                int.class, true);
        CONNECTIONPACKETDATA = ReflectionHelper.getFieldFromClass(NetworkStatGatherer.class, "connectionPacketData",
                Map.class, true);
    }
}
