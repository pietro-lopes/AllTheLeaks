package dev.uncandango.alltheleaks.leaks.client.mods.treeharvester;

import com.mojang.datafixers.util.Pair;
import com.serilum.treeharvester_common_forge.data.Variables;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

import java.util.concurrent.ConcurrentHashMap;

@Issue(modId = "treeharvester", versionRange = "[11.2,)", description = "Removes the old client player from `Variables#harvestAttempts` on client clone")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(Variables.class, "harvestAttempts", ConcurrentHashMap.class, true);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::removeOldPlayer);
    }

    private void removeOldPlayer(ClientPlayerNetworkEvent.Clone event) {
        Variables.harvestAttempts.keySet().removeIf(key -> ((Pair<?, ?>) key).getSecond() == event.getOldPlayer());
    }
}
