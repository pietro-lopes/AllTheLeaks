package dev.uncandango.alltheleaks.leaks.common.mods.rctapi;

import com.gitlab.srcmc.rctapi.api.RCTApi;
import com.gitlab.srcmc.rctapi.api.models.converter.TrainerModelConverter;
import com.gitlab.srcmc.rctapi.api.trainer.TrainerRegistry;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.stream.Stream;

@Issue(modId = "rctapi", versionRange = "[0.14.5-beta,)", description = "Clears the trainers and `TrainerRegistry#tmc` when the server stops, they hold the level and the server", suspects = {
        "com.gitlab.srcmc.rctapi.api.RCTApi#instances",
        "com.gitlab.srcmc.rctmod.ModCommon#RCT" }, through = "com.gitlab.srcmc.rctapi.api.trainer.TrainerRegistry")
public class UntrackedIssue002 {
    public static final VarHandle CONVERTER;

    static {
        CONVERTER = ReflectionHelper.getFieldFromClass(TrainerRegistry.class, "tmc", TrainerModelConverter.class,
                false);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(RCTApi.class, "getInstances", MethodType.methodType(Stream.class), true);
        ReflectionHelper.getMethodFromClass(RCTApi.class, "getTrainerRegistry",
                MethodType.methodType(TrainerRegistry.class), false);
        ReflectionHelper.getMethodFromClass(TrainerRegistry.class, "clear", MethodType.methodType(void.class), false);
    }

    public UntrackedIssue002() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearRegistries);
    }

    // Each server does the same when it starts, and then registers all trainers again
    private void clearRegistries(ServerStoppedEvent event) {
        RCTApi.getInstances().forEach(instance -> {
            var registry = instance.getValue().getTrainerRegistry();
            registry.clear();
            CONVERTER.set(registry, (TrainerModelConverter) null);
        });
    }
}
