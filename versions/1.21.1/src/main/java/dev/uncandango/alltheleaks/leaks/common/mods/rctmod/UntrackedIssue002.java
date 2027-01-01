package dev.uncandango.alltheleaks.leaks.common.mods.rctmod;

import com.gitlab.srcmc.rctmod.api.RCTMod;
import com.gitlab.srcmc.rctmod.api.service.TrainerManager;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.packs.resources.ResourceManager;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;

@Issue(modId = "rctmod", versionRange = "[0.19.2-beta,)", description = "Clears `TrainerManager#resourceManager` when the server stops")
public class UntrackedIssue002 {
    public static final VarHandle RESOURCE_MANAGER;

    static {
        RESOURCE_MANAGER = ReflectionHelper.getFieldFromClass(TrainerManager.class, "resourceManager",
                ResourceManager.class, false);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(RCTMod.class, "getInstance", MethodType.methodType(RCTMod.class), true);
        ReflectionHelper.getMethodFromClass(RCTMod.class, "getTrainerManager",
                MethodType.methodType(TrainerManager.class), false);
    }

    public UntrackedIssue002() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearResourceManager);
    }

    // The next server sets it when it loads its data packs, which is before it starts
    private void clearResourceManager(ServerStoppedEvent event) {
        RESOURCE_MANAGER.set(RCTMod.getInstance().getTrainerManager(), (ResourceManager) null);
    }
}
