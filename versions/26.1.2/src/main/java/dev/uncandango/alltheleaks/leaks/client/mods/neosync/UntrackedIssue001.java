package dev.uncandango.alltheleaks.leaks.client.mods.neosync;

import com.breakinblocks.neosync.client.render.block.entity.AbstractShellContainerBlockEntityRenderer;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "neosync", versionRange = "[26.1.2-1.7.9,)", description = "Clears `AbstractShellContainerBlockEntityRenderer#shellEntities` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle RENDERERS;
    public static final VarHandle SHELL_ENTITIES;

    static {
        RENDERERS = ReflectionHelper.getFieldFromClass(BlockEntityRenderDispatcher.class, "renderers", Map.class,
                false);
        SHELL_ENTITIES = ReflectionHelper.getFieldFromClass(AbstractShellContainerBlockEntityRenderer.class,
                "shellEntities", Map.class, false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearShellEntities);
    }

    // The keys of the map are weak, but each value keeps the level, and the level keeps the key
    private void clearShellEntities(UpdateableLevel.RenderEnginesUpdated event) {
        var renderers = (Map<?, ?>) RENDERERS.get(Minecraft.getInstance().getBlockEntityRenderDispatcher());
        renderers.values().forEach(renderer -> {
            if (renderer instanceof AbstractShellContainerBlockEntityRenderer<?> shellRenderer) {
                ((Map<?, ?>) SHELL_ENTITIES.get(shellRenderer)).clear();
            }
        });
    }
}
