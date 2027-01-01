package dev.uncandango.alltheleaks.leaks.client.mods.createthrusters;

import com.rieno.gadgetsandgizmos.neoforge.client.PlayerMannequinRenderer;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "createthrusters", versionRange = "[2.2.4,)", description = "Clears `PlayerMannequinRenderer#players` when the client level changes")
public class UntrackedIssue003 {
    public static final VarHandle RENDERERS;
    public static final VarHandle PLAYERS;

    static {
        RENDERERS = ReflectionHelper.getFieldFromClass(EntityRenderDispatcher.class, "renderers", Map.class, false);
        PLAYERS = ReflectionHelper.getFieldFromClass(PlayerMannequinRenderer.class, "players", Map.class, false);
    }

    public UntrackedIssue003() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearPlayers);
    }

    // The mod only removes old mannequins when it renders another one
    private void clearPlayers(UpdateableLevel.RenderEnginesUpdated event) {
        var renderers = (Map<?, ?>) RENDERERS.get(Minecraft.getInstance().getEntityRenderDispatcher());
        renderers.values().forEach(renderer -> {
            if (renderer instanceof PlayerMannequinRenderer mannequinRenderer)
                ((Map<?, ?>) PLAYERS.get(mannequinRenderer)).clear();
        });
    }
}
