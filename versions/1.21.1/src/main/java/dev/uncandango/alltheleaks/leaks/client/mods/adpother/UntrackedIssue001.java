package dev.uncandango.alltheleaks.leaks.client.mods.adpother;

import com.endertech.minecraft.forge.items.GlassMeter;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

@Issue(modId = "adpother", versionRange = "[9.1.18.1,)", description = "Removes old players and the entities of old levels from `GlassMeter#carriers`")
public class UntrackedIssue001 {
    public static final VarHandle CARRIERS;
    private static List<GlassMeter> glassMeters;

    static {
        CARRIERS = ReflectionHelper.getFieldFromClass(GlassMeter.class, "carriers", Map.class, false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearOldEntities);
        gameBus.addListener(this::removeOldPlayer);
    }

    private void clearOldEntities(UpdateableLevel.RenderEnginesUpdated event) {
        removeCarriers(entity -> entity.level() != event.getLevel());
    }

    private void removeOldPlayer(ClientPlayerNetworkEvent.Clone event) {
        removeCarriers(entity -> entity == event.getOldPlayer());
    }

    @SuppressWarnings("unchecked")
    private static void removeCarriers(Predicate<Entity> predicate) {
        // Only on first use, all items are registered by then
        if (glassMeters == null) {
            glassMeters = BuiltInRegistries.ITEM.stream()
                    .filter(GlassMeter.class::isInstance)
                    .map(GlassMeter.class::cast)
                    .toList();
        }
        for (var glassMeter : glassMeters) {
            ((Map<?, Entity>) CARRIERS.get(glassMeter)).values().removeIf(predicate);
        }
    }
}
