package dev.uncandango.alltheleaks.leaks.common.mods.uranus;

import com.iafenvoy.uranus.object.entity.pathfinding.raycoms.ChunkCache;
import com.iafenvoy.uranus.object.entity.pathfinding.raycoms.PathResult;
import com.iafenvoy.uranus.object.entity.pathfinding.raycoms.pathjobs.AbstractPathJob;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.chunk.LevelChunk;

import java.lang.invoke.VarHandle;
import java.util.Arrays;
import java.util.concurrent.Callable;

@Issue(modId = "uranus", versionRange = "[2.2.2,)", mixins = "main.UranusPathResultMixin", description = "Clears the chunks of `ChunkCache#chunkArray` when the path is calculated. Mobs keep the finished job while they follow the path", suspects = "com.iafenvoy.uranus.object.entity.pathfinding.raycoms.AdvancedPathNavigate#pathResult")
public class UntrackedIssue001 {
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
