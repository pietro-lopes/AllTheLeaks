package dev.uncandango.alltheleaks.leaks.common.mods.unlitcampfire;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.LevelEvent;

import java.lang.invoke.VarHandle;
import java.util.Set;

@Issue(modId = "unlitcampfire", versionRange = "[1.20-1.8.1.0,)", suspects = {
        "cech12.unlitcampfire.UnlitCampfireMod#CAMPFIRES" }, description = "Removes the campfires of a level from `UnlitCampfireMod#CAMPFIRES` when it is unloaded")
public class UntrackedIssue001 {
    private static final VarHandle CAMPFIRES;

    static {
        CAMPFIRES = ReflectionHelper.getFieldFromClass(
                ReflectionHelper.getClass("cech12.unlitcampfire.UnlitCampfireMod"),
                "CAMPFIRES", Set.class, true);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::forgetCampfires);
    }

    private void forgetCampfires(LevelEvent.Unload event) {
        // It only has campfires of the server
        if (event.getLevel() instanceof ServerLevel level) {
            Set<BlockEntity> campfires = ReflectionHelper.cast(CAMPFIRES.get());
            campfires.removeIf(campfire -> campfire.getLevel() == level);
        }
    }
}
