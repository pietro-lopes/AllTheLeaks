package dev.uncandango.alltheleaks.leaks.common.mods.patchouli;

import com.google.common.collect.MapMaker;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;
import vazkii.patchouli.common.multiblock.AbstractMultiblock;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.Collections;
import java.util.Set;

@Issue(modId = "patchouli", versionRange = "[26.1-94,)", mixins = "main.AbstractMultiblockMixin", description = "Clears `AbstractMultiblock#world` when that level is unloaded")
public class UntrackedIssue001 {
    public static final VarHandle WORLD;

    static {
        WORLD = ReflectionHelper.getFieldFromClass(AbstractMultiblock.class, "world", Level.class, false);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(AbstractMultiblock.class, "setWorld",
                MethodType.methodType(void.class, Level.class), false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearLevel);
    }

    // Used by the mixin. It is a separate class so the mixin still works when a check above fails
    public static class UsedMultiblocks {
        // Not only the registered ones, a book page can have its own multiblock. Weak keys are compared by identity
        private static final Set<AbstractMultiblock> MULTIBLOCKS = Collections
                .newSetFromMap(new MapMaker().weakKeys().makeMap());

        public static void add(AbstractMultiblock multiblock) {
            MULTIBLOCKS.add(multiblock);
        }
    }

    // The level is set again before each use. Client and server share the multiblocks, so the other level is kept
    private void clearLevel(LevelEvent.Unload event) {
        UsedMultiblocks.MULTIBLOCKS.forEach(multiblock -> {
            if (WORLD.get(multiblock) == event.getLevel()) {
                multiblock.setWorld(null);
            }
        });
    }
}
