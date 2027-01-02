package dev.uncandango.alltheleaks.leaks.client.mods.mca;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.Map;
import java.util.Set;

@Issue(modId = "mca", versionRange = "[7.7.0,)", description = "Clears `MCAClient#fallbackVillager` on client level update, and the villagers of the players when the world is left")
public class UntrackedIssue001 {
    private static final VarHandle FALLBACK_VILLAGER;
    private static final VarHandle PLAYER_DATA;
    private static final VarHandle PLAYER_DATA_REQUESTS;

    static {
        var client = ReflectionHelper.getClass("net.conczin.mca.MCAClient");
        var villager = ReflectionHelper.getClass("net.conczin.mca.entity.VillagerEntityMCA");
        FALLBACK_VILLAGER = ReflectionHelper.getFieldFromClass(client, "fallbackVillager", villager, true);
        PLAYER_DATA = ReflectionHelper.getFieldFromClass(client, "playerData", Map.class, true);
        PLAYER_DATA_REQUESTS = ReflectionHelper.getFieldFromClass(client, "playerDataRequests", Set.class, true);
    }

    public UntrackedIssue001() {
        NeoForge.EVENT_BUS.addListener(this::clearVillagers);
    }

    // The mod makes the fallback again when it needs it, and older versions keep the others after leaving
    private void clearVillagers(UpdateableLevel.RenderEnginesUpdated event) {
        FALLBACK_VILLAGER.set((Object) null);
        if (event.getLevel() == null) {
            ((Map<?, ?>) PLAYER_DATA.get()).clear();
            ((Set<?>) PLAYER_DATA_REQUESTS.get()).clear();
        }
    }
}
