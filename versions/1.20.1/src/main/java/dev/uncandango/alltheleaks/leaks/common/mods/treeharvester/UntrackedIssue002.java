package dev.uncandango.alltheleaks.leaks.common.mods.treeharvester;

import com.mojang.datafixers.util.Pair;
import com.serilum.treeharvester_common_forge.data.Variables;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.LevelEvent;

import java.util.concurrent.ConcurrentHashMap;

@Issue(modId = "treeharvester", versionRange = "[11.2,)", description = "Removes old players and unloaded levels from `Variables#harvestAttempts`. The mod only removes players when the next tree is cut")
public class UntrackedIssue002 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(Variables.class, "harvestAttempts", ConcurrentHashMap.class, true);
    }

    public UntrackedIssue002() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::removeLevel);
        gameBus.addListener(this::removeOldPlayer);
        gameBus.addListener(this::removePlayerOnLogout);
    }

    // On both sides
    private void removeLevel(LevelEvent.Unload event) {
        Variables.harvestAttempts.keySet().removeIf(key -> ((Pair<?, ?>) key).getFirst() == event.getLevel());
    }

    private void removeOldPlayer(PlayerEvent.Clone event) {
        Variables.harvestAttempts.keySet().removeIf(key -> ((Pair<?, ?>) key).getSecond() == event.getOriginal());
    }

    private void removePlayerOnLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        Variables.harvestAttempts.keySet().removeIf(key -> ((Pair<?, ?>) key).getSecond() == event.getEntity());
    }
}
