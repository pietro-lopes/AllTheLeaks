package dev.uncandango.alltheleaks.leaks.client.mods.fusion;

import com.supermartijn642.fusion.entity.model.FusionModelPart;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import net.neoforged.neoforge.common.NeoForge;

@Issue(modId = "fusion", versionRange = "[1.3.18,)", description = "Clears the last entity render state kept by `FusionModelPart#RENDER_STATE_CONTEXT`")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        var dummy = FusionModelPart.RENDER_STATE_CONTEXT;
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearRenderState);
    }

    // Other mods can add the entity itself to its render state, which then keeps the level.
    // This event is posted by the render thread, the one that sets it
    private void clearRenderState(UpdateableLevel.RenderEnginesUpdated event) {
        FusionModelPart.RENDER_STATE_CONTEXT.remove();
    }
}
