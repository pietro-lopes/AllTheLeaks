package dev.uncandango.alltheleaks.leaks.common.mods.iceandfire;

import com.github.alexthe666.iceandfire.entity.util.MyrmexHive;
import com.github.alexthe666.iceandfire.world.gen.WorldGenMyrmexHive;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.registries.ForgeRegistries;

@Issue(modId = "iceandfire", versionRange = "[2.1.13,)", description = "Clears the last generated hive of `WorldGenMyrmexHive#hive` on server stopped", suspects = "com.github.alexthe666.iceandfire.entity.util.MyrmexHive#world")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(WorldGenMyrmexHive.class, "hive", MyrmexHive.class, false);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearHives);
    }

    // Not before, the threads that generate chunks can still use it
    private void clearHives(ServerStoppedEvent event) {
        for (var feature : ForgeRegistries.FEATURES) {
            if (feature instanceof WorldGenMyrmexHive nest)
                nest.hive = null;
        }
    }
}
