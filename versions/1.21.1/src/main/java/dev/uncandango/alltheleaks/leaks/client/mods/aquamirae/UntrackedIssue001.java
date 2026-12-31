package dev.uncandango.alltheleaks.leaks.client.mods.aquamirae;

import dev.obscuria.aquamirae.client.AquamiraeClient;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;
import software.bernie.geckolib.loading.math.MathParser;

import java.lang.invoke.MethodType;
import java.util.function.DoubleSupplier;

@Issue(modId = "aquamirae", versionRange = "[7.2.13,)", description = "Resets the Molang variable with the last rendered Shellback or Scuttler when the client level changes")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(AquamiraeClient.class, "MOLANG_SCUTTLER_WALK", String.class, true);
        ReflectionHelper.getMethodFromClass(MathParser.class, "setVariable",
                MethodType.methodType(void.class, String.class, DoubleSupplier.class), true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::resetVariable);
    }

    // The models set it again for each entity they render
    private void resetVariable(UpdateableLevel.RenderEnginesUpdated event) {
        MathParser.setVariable(AquamiraeClient.MOLANG_SCUTTLER_WALK, () -> 0);
    }
}
