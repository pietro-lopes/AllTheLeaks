package dev.uncandango.alltheleaks.leaks.common.mods.citadel;

import com.github.alexthe666.citadel.server.entity.pathfinding.raycoms.ChunkCache;
import com.github.alexthe666.citadel.server.entity.pathfinding.raycoms.PathResult;
import com.github.alexthe666.citadel.server.entity.pathfinding.raycoms.pathjobs.AbstractPathJob;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.chunk.LevelChunk;

import java.lang.invoke.VarHandle;
import java.util.Arrays;
import java.util.concurrent.Callable;

@Issue(modId = "citadel", versionRange = "[2.5.0,)", mixins = "main.PathResultMixin", description = "Clears the chunks of `ChunkCache#chunkArray` when the path is calculated. Mobs keep the finished job while they follow the path", suspects = "com.github.alexthe666.citadel.server.entity.pathfinding.raycoms.AdvancedPathNavigate#pathResult")
public class UntrackedIssue003 {
    public static final VarHandle JOB;
    public static final VarHandle WORLD;
    public static final VarHandle CHUNK_ARRAY;

    static {
        JOB = ReflectionHelper.getFieldFromClass(PathResult.class, "job", Callable.class, false);
        WORLD = ReflectionHelper.getFieldFromClass(AbstractPathJob.class, "world", LevelReader.class, false);
        CHUNK_ARRAY = ReflectionHelper.getFieldFromClass(ChunkCache.class, "chunkArray", LevelChunk[][].class, false);
    }

    // The job itself stays, the mod compares its type. A chunk that isn't there is air for the cache
    public static void clearChunks(PathResult<?> result) {
        if (JOB.get(result) instanceof AbstractPathJob job && WORLD.get(job) instanceof ChunkCache cache) {
            for (var chunks : (LevelChunk[][]) CHUNK_ARRAY.get(cache))
                Arrays.fill(chunks, null);
        }
    }
}
