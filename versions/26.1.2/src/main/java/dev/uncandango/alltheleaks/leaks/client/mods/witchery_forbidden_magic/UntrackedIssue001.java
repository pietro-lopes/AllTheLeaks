package dev.uncandango.alltheleaks.leaks.client.mods.witchery_forbidden_magic;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "witchery_forbidden_magic", versionRange = "[0.6.2,)", description = "Clears `AvatarRenderer#witchery$lastRenderState` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle PLAYER_RENDERERS;
    public static final VarHandle MANNEQUIN_RENDERERS;
    public static final VarHandle LAST_RENDER_STATE;

    static {
        PLAYER_RENDERERS = ReflectionHelper.getFieldFromClass(EntityRenderDispatcher.class, "playerRenderers",
                Map.class, false);
        MANNEQUIN_RENDERERS = ReflectionHelper.getFieldFromClass(EntityRenderDispatcher.class, "mannequinRenderers",
                Map.class, false);
        // Added by the mixin of the mod
        LAST_RENDER_STATE = ReflectionHelper.getFieldFromClass(AvatarRenderer.class, "witchery$lastRenderState",
                AvatarRenderState.class, false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearLastRenderState);
    }

    private void clearLastRenderState(UpdateableLevel.RenderEnginesUpdated event) {
        var dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        clear((Map<?, ?>) PLAYER_RENDERERS.get(dispatcher));
        clear((Map<?, ?>) MANNEQUIN_RENDERERS.get(dispatcher));
    }

    private static void clear(Map<?, ?> renderers) {
        renderers.values().forEach(
                renderer -> LAST_RENDER_STATE.set((AvatarRenderer<?>) renderer, (AvatarRenderState) null));
    }
}
