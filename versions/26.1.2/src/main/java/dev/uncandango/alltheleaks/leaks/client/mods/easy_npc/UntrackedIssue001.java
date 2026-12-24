package dev.uncandango.alltheleaks.leaks.client.mods.easy_npc;

import de.markusbordihn.easynpc.entity.LivingEntityManager;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Issue(modId = "easy_npc", versionRange = "[7.22.2,)", description = "Removes NPCs of previous levels from `LivingEntityManager#npcEntityMapClient`")
public class UntrackedIssue001 {
    public static final VarHandle NPC_ENTITY_MAP_CLIENT;

    static {
        NPC_ENTITY_MAP_CLIENT = ReflectionHelper.getFieldFromClass(LivingEntityManager.class, "npcEntityMapClient",
                ConcurrentHashMap.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::removeOldNpcs);
    }

    private void removeOldNpcs(UpdateableLevel.RenderEnginesUpdated event) {
        ((Map<?, ?>) NPC_ENTITY_MAP_CLIENT.get()).values()
                .removeIf(npc -> npc instanceof Entity entity && entity.level() != event.getLevel());
    }
}
