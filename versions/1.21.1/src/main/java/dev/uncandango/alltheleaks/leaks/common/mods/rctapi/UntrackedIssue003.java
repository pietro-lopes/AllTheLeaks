package dev.uncandango.alltheleaks.leaks.common.mods.rctapi;

import com.gitlab.srcmc.rctapi.api.trainer.TrainerNPC;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import java.lang.invoke.VarHandle;

@Issue(modId = "rctapi", versionRange = "[0.14.5-beta,)", description = "Clears `TrainerNPC#dummyEntity` when the server stops")
public class UntrackedIssue003 {
    public static final VarHandle DUMMY_ENTITY;

    static {
        DUMMY_ENTITY = ReflectionHelper.getFieldFromClass(TrainerNPC.class, "dummyEntity", LivingEntity.class, true);
    }

    public UntrackedIssue003() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearDummyEntity);
    }

    private void clearDummyEntity(ServerStoppedEvent event) {
        DUMMY_ENTITY.set((LivingEntity) null);
    }
}
