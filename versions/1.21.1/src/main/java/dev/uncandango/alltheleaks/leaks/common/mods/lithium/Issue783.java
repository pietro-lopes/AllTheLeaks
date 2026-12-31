package dev.uncandango.alltheleaks.leaks.common.mods.lithium;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.caffeinemc.mods.lithium.common.world.GameEventDispatcherStorage;
import net.caffeinemc.mods.lithium.common.world.LithiumData;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.ChunkEvent;

import java.lang.invoke.MethodType;

@Issue(issueId = "#783", modId = "lithium", versionRange = "[0.14.6,)", description = "Removes unloaded chunks from `GameEventDispatcherStorage`", suspects = "net.caffeinemc.mods.lithium.common.world.GameEventDispatcherStorage#storage")
public class Issue783 {
    static {
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(GameEventDispatcherStorage.class, "removeChunk",
                MethodType.methodType(void.class, long.class), false);
        ReflectionHelper.getMethodFromClass(LithiumData.Data.class, "gameEventDispatchers",
                MethodType.methodType(GameEventDispatcherStorage.class), false);
        ReflectionHelper.getMethodFromClass(LithiumData.class, "lithium$getData",
                MethodType.methodType(LithiumData.Data.class), false);
    }

    public Issue783() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::removeChunk);
    }

    // Lithium removes the chunk when it is no longer accessible, but adds it again when its ticket level drops further
    // before it is unloaded. There can't be a newer chunk in this position yet, that would have reused this one
    private void removeChunk(ChunkEvent.Unload event) {
        // Not there when mixin.util.data_storage is off in the config of Lithium
        if (event.getLevel() instanceof ServerLevel level && (Object) level instanceof LithiumData lithium) {
            lithium.lithium$getData().gameEventDispatchers().removeChunk(event.getChunk().getPos().toLong());
        }
    }
}
