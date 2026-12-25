package dev.uncandango.alltheleaks.leaks.client.mods.aquamirae;

import dev.obscuria.aquamirae.client.AquamiraeClient;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.neoforged.neoforge.common.NeoForge;
import software.bernie.geckolib.loading.math.MathParser;

@Issue(modId = "aquamirae", versionRange = "[7.2.13,)", description = "Resets the Molang variable with the last rendered Shellback or Scuttler when the client level changes")
public class UntrackedIssue001 {
    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::resetVariable);
    }

    // The models set it again for each entity they render
    private void resetVariable(UpdateableLevel.RenderEnginesUpdated event) {
        MathParser.setVariable(AquamiraeClient.MOLANG_SCUTTLER_WALK, () -> 0);
    }
}
