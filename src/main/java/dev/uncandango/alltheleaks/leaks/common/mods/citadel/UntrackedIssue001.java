//? if <=1.21.1 {
/*package dev.uncandango.alltheleaks.leaks.common.mods.citadel;

import com.github.alexthe666.citadel.server.world.CitadelServerData;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
//? if <=1.20.1 {
/^import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStoppingEvent;
^///?} else {
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
//?}

import java.lang.invoke.VarHandle;
import java.util.Map;

//? if <=1.20.1 {
/^@Issue(modId = "citadel", versionRange = "[2.5.4,2.6.3)", description = "Clears server from `CitadelServerData#dataMap` on stop")
^///?} else {
@Issue(modId = "citadel", versionRange = "[2.5.4,)", description = "Clears server from `CitadelServerData#dataMap` on stop")
//?}
public class UntrackedIssue001 {
    public static final VarHandle DATA_MAP;

    static {
        DATA_MAP = ReflectionHelper.getFieldFromClass(CitadelServerData.class, "dataMap", Map.class, true);
    }

    public UntrackedIssue001() {
        //? if <=1.20.1 {
        /^var gameBus = MinecraftForge.EVENT_BUS;
        ^///?} else {
        var gameBus = NeoForge.EVENT_BUS;
        //?}
        gameBus.addListener(this::clearServerFromNetworkMap);
    }

    @SuppressWarnings("rawtypes")
    private void clearServerFromNetworkMap(ServerStoppingEvent event) {
        ((Map) DATA_MAP.get()).remove(event.getServer());
    }
}
*///?}
