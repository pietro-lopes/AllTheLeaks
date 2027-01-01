package dev.uncandango.alltheleaks.leaks.client.mods.mca;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.VarHandle;
import java.util.Map;
import java.util.Set;

@Issue(modId = "mca", versionRange = "[7.5.3,)", suspects = { "forge.net.conczin.mca.MCAClient#fallbackVillager",
        "forge.net.conczin.mca.MCAClient#playerData" }, description = "Clears `MCAClient#fallbackVillager` on client level update, and the villagers of the players when the world is left")
public class UntrackedIssue001 {
    private static final VarHandle FALLBACK_VILLAGER;
    private static final VarHandle PLAYER_DATA;
    private static final VarHandle PLAYER_DATA_REQUESTS;

    static {
        // The package of older versions is the second one
        var client = ReflectionHelper.getFirstClass("forge.net.conczin.mca.MCAClient", "forge.net.mca.MCAClient");
        var villager = ReflectionHelper.getFirstClass("forge.net.conczin.mca.entity.VillagerEntityMCA",
                "forge.net.mca.entity.VillagerEntityMCA");
        FALLBACK_VILLAGER = ReflectionHelper.getFieldFromClass(client, "fallbackVillager", villager, true);
        PLAYER_DATA = ReflectionHelper.getFieldFromClass(client, "playerData", Map.class, true);
        PLAYER_DATA_REQUESTS = ReflectionHelper.getFieldFromClass(client, "playerDataRequests", Set.class, true);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearVillagers);
    }

    // The mod makes the fallback again when it needs it, and clears the others itself after joining a level
    private void clearVillagers(UpdateableLevel.RenderEnginesUpdated event) {
        FALLBACK_VILLAGER.set((Object) null);
        if (event.getLevel() == null) {
            ((Map<?, ?>) PLAYER_DATA.get()).clear();
            ((Set<?>) PLAYER_DATA_REQUESTS.get()).clear();
        }
    }
}
