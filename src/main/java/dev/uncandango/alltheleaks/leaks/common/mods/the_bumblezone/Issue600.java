//? if >1.20.1 {
package dev.uncandango.alltheleaks.leaks.common.mods.the_bumblezone;

import com.telepathicgrunt.the_bumblezone.worldgen.features.BlockEntityCombOre;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.lang.invoke.VarHandle;
import java.util.Map;

//? if <=1.21.1 {
/*@Issue(issueId = "#600", modId = "the_bumblezone", versionRange = "(,7.20.4)", description = "Clears `BlockEntityCombOre#CACHED_CHUNKS_ALL_WORLDS` on server stopped")
*///?} else {
@Issue(issueId = "#600", modId = "the_bumblezone", versionRange = "[7.19.9+26.1.2-neoforge]", description = "Clears `BlockEntityCombOre#CACHED_CHUNKS_ALL_WORLDS` on server stopped")
//?}
public class Issue600 {
    public static final VarHandle CACHED_CHUNKS;

    static {
        CACHED_CHUNKS = ReflectionHelper.getFieldFromClass(BlockEntityCombOre.class, "CACHED_CHUNKS_ALL_WORLDS",
                Map.class, true);
    }

    public Issue600() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearCachedChunks);
    }

    // https://github.com/TelepathicGrunt/Bumblezone/issues/600
    // The maps are weak, but the chunks keep their dimension key alive and small chunk positions are cached Longs
    private void clearCachedChunks(ServerStoppedEvent event) {
        ((Map<?, ?>) CACHED_CHUNKS.get()).clear();
    }
}
//?}
