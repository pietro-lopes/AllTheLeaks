package dev.uncandango.alltheleaks.leaks.common.mods.lithium;

import dev.uncandango.alltheleaks.annotation.Issue;
import net.caffeinemc.mods.lithium.common.world.LithiumData;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.ChunkEvent;

@Issue(issueId = "#783", modId = "lithium", versionRange = "[0.14.6,)", description = "Removes unloaded chunks from `GameEventDispatcherStorage`")
public class Issue783 {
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
