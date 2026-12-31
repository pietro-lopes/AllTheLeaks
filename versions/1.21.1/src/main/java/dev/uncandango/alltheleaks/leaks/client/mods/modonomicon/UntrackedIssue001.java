package dev.uncandango.alltheleaks.leaks.client.mods.modonomicon;

import com.klikli_dev.modonomicon.api.multiblock.Multiblock;
import com.klikli_dev.modonomicon.client.render.MultiblockPreviewRenderer;
import com.klikli_dev.modonomicon.data.MultiblockDataManager;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "modonomicon", versionRange = "[1.120.4,)", description = "Clears the level of all multiblocks and the block entities of `MultiblockPreviewRenderer` when the client level changes",
        suspects = "com.klikli_dev.modonomicon.client.render.MultiblockPreviewRenderer#multiblock")
public class UntrackedIssue001 {
    public static final VarHandle BLOCK_ENTITY_CACHE;

    static {
        BLOCK_ENTITY_CACHE = ReflectionHelper.getFieldFromClass(MultiblockPreviewRenderer.class, "blockEntityCache",
                Map.class, true);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(Multiblock.class, "setLevel",
                MethodType.methodType(void.class, Level.class), false);
        ReflectionHelper.getMethodFromClass(MultiblockPreviewRenderer.class, "getMultiblock",
                MethodType.methodType(Multiblock.class), true);
        ReflectionHelper.getMethodFromClass(MultiblockDataManager.class, "get",
                MethodType.methodType(MultiblockDataManager.class), true);
        ReflectionHelper.getMethodFromClass(MultiblockDataManager.class, "getMultiblocks",
                MethodType.methodType(Map.class), false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearPreview);
    }

    // The preview stays as it is, the renderer sets the level and creates the block entities again
    private void clearPreview(UpdateableLevel.RenderEnginesUpdated event) {
        var multiblock = MultiblockPreviewRenderer.getMultiblock();
        if (multiblock != null)
            multiblock.setLevel(null);
        // The ones previewed before still have the level, replacing or removing a preview does not clear it
        MultiblockDataManager.get().getMultiblocks().values().forEach(previewed -> previewed.setLevel(null));
        ((Map<?, ?>) BLOCK_ENTITY_CACHE.get()).clear();
    }
}
