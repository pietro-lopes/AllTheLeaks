package dev.uncandango.alltheleaks.leaks.common.mods.minecolonies;

import com.minecolonies.core.entity.pathfinding.pathjobs.AbstractPathJob;
import com.minecolonies.core.entity.pathfinding.pathresults.PathResult;
import com.minecolonies.core.entity.pathfinding.world.CachingBlockLookup;
import com.minecolonies.core.entity.pathfinding.world.ChunkCache;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;

import java.lang.invoke.VarHandle;
import java.util.Arrays;

@Issue(modId = "minecolonies", versionRange = "[1.1.701-1.21.1-snapshot,)", mixins = { "main.MineColoniesPathJobMixin",
        "main.MineColoniesPathResultMixin" }, suspects = {
                "com.minecolonies.core.entity.citizen.EntityCitizen#citizenAI",
                "com.minecolonies.core.entity.pathfinding.navigation.MinecoloniesAdvancedPathNavigate#pathResult",
                "com.minecolonies.core.entity.pathfinding.pathresults.PathResult#job" }, through = "com.minecolonies.core.entity.pathfinding.pathresults.PathResult", description = "Empties the `ChunkCache` of a path job when its search is done or was cancelled. The AI of citizens, like `EntityAICitizenChild#visitingPath`, keeps the result with the job")
public class UntrackedIssue001 {
    private static final LevelChunk[][] NO_CHUNKS = new LevelChunk[0][0];

    private static final VarHandle WORLD;
    private static final VarHandle CHUNK_ARRAY;
    private static final VarHandle CACHED_BLOCK_LOOKUP;
    private static final VarHandle CHUNK;
    private static final VarHandle TOTAL_NODES_VISITED;
    private static final VarHandle JOB;

    static {
        WORLD = ReflectionHelper.getFieldFromClass(AbstractPathJob.class, "world", LevelReader.class, false);
        CHUNK_ARRAY = ReflectionHelper.getFieldFromClass(ChunkCache.class, "chunkArray", LevelChunk[][].class, false);
        CACHED_BLOCK_LOOKUP = ReflectionHelper.getFieldFromClass(AbstractPathJob.class, "cachedBlockLookup",
                CachingBlockLookup.class, false);
        CHUNK = ReflectionHelper.getFieldFromClass(CachingBlockLookup.class, "chunk", ChunkAccess.class, false);
        TOTAL_NODES_VISITED = ReflectionHelper.getFieldFromClass(AbstractPathJob.class, "totalNodesVisited", int.class,
                false);
        // Its type is another one in older versions
        var jobType = Arrays.stream(PathResult.class.getDeclaredFields()).filter(field -> field.getName().equals("job"))
                .findFirst().orElseThrow().getType();
        JOB = ReflectionHelper.getFieldFromClass(PathResult.class, "job", jobType, false);
    }

    /** The search is the only one that reads them. The cache takes missing chunks as not loaded */
    public static void releaseChunks(AbstractPathJob job) {
        if (WORLD.get(job) instanceof ChunkCache cache)
            CHUNK_ARRAY.set(cache, NO_CHUNKS);
        var lookup = (CachingBlockLookup) CACHED_BLOCK_LOOKUP.get(job);
        if (lookup != null)
            CHUNK.set(lookup, null);
    }

    /** A search that is already running releases them itself at its end, one that did not start never gets there */
    public static void onCancel(PathResult<?> result) {
        if (JOB.get(result) instanceof AbstractPathJob job && (int) TOTAL_NODES_VISITED.get(job) == 0)
            releaseChunks(job);
    }
}
