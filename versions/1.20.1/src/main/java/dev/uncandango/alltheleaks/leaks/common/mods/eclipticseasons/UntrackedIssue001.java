package dev.uncandango.alltheleaks.leaks.common.mods.eclipticseasons;

import com.teamtea.eclipticseasons.common.core.map.MapChecker;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppedEvent;

import java.lang.invoke.MethodType;

@Issue(modId = "eclipticseasons", versionRange = "[0.12.0-pre13,)", description = "Calls `MapChecker#unloadLevel` again when the server has stopped. The mod adds the level again when something asks for its season after the unload event", suspects = "com.teamtea.eclipticseasons.common.core.map.MapChecker#REGION_LIST_COLLECTOR")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(MapChecker.class, "unloadLevel",
                MethodType.methodType(void.class, Level.class), true);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::unloadLevels);
    }

    private void unloadLevels(ServerStoppedEvent event) {
        for (var level : event.getServer().getAllLevels())
            MapChecker.unloadLevel(level);
    }
}
