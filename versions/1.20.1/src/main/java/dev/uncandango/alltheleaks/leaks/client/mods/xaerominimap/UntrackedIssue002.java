package dev.uncandango.alltheleaks.leaks.client.mods.xaerominimap;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import xaero.common.XaeroMinimapSession;
import xaero.common.minimap.MinimapProcessor;
import xaero.common.minimap.write.MinimapWriter;
import xaero.common.minimap.write.biome.BiomeBlendCalculator;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;

@Issue(modId = "xaerominimap", versionRange = "[24.7.1,)", suspects = {
        "xaero.common.minimap.write.biome.BiomeBlendCalculator#original" }, description = "Updates `BiomeBlendCalculator#original` on client level update. The mod only does it when it draws the minimap")
public class UntrackedIssue002 {
    private static final VarHandle BIOME_BLEND_CALCULATOR;
    private static final VarHandle ORIGINAL;

    static {
        BIOME_BLEND_CALCULATOR = ReflectionHelper.getFieldFromClass(MinimapWriter.class, "biomeBlendCalculator",
                BiomeBlendCalculator.class, false);
        ORIGINAL = ReflectionHelper.getFieldFromClass(BiomeBlendCalculator.class, "original", Level.class, false);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(XaeroMinimapSession.class, "getCurrentSession",
                MethodType.methodType(XaeroMinimapSession.class), true);
        ReflectionHelper.getMethodFromClass(XaeroMinimapSession.class, "getMinimapProcessor",
                MethodType.methodType(MinimapProcessor.class), false);
        ReflectionHelper.getMethodFromClass(MinimapProcessor.class, "getMinimapWriter",
                MethodType.methodType(MinimapWriter.class), false);
    }

    public UntrackedIssue002() {
        MinecraftForge.EVENT_BUS.addListener(this::updateLevel);
    }

    // Not cleared, because the writer can be in the middle of a map and only sets it at the start of the next one
    private void updateLevel(UpdateableLevel.RenderEnginesUpdated event) {
        var session = XaeroMinimapSession.getCurrentSession();
        if (session == null || session.getMinimapProcessor() == null)
            return;
        var calculator = (BiomeBlendCalculator) BIOME_BLEND_CALCULATOR.get(session.getMinimapProcessor()
                .getMinimapWriter());
        if (ORIGINAL.get(calculator) != null)
            ORIGINAL.set(calculator, (Level) event.getLevel());
    }
}
