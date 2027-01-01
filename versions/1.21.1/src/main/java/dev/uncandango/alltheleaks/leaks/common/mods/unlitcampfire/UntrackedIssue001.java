package dev.uncandango.alltheleaks.leaks.common.mods.unlitcampfire;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

import java.lang.invoke.VarHandle;
import java.util.Set;

@Issue(modId = "unlitcampfire", versionRange = "[1.21-3.1.0.1,)", suspects = {
        "de.cech12.unlitcampfire.CommonLoader#CAMPFIRES" }, description = "Removes the campfires of a level from `CommonLoader#CAMPFIRES` when it is unloaded")
public class UntrackedIssue001 {
    private static final VarHandle CAMPFIRES;

    static {
        CAMPFIRES = ReflectionHelper.getFieldFromClass(
                ReflectionHelper.getClass("de.cech12.unlitcampfire.CommonLoader"),
                "CAMPFIRES", Set.class, true);
    }

    public UntrackedIssue001() {
        NeoForge.EVENT_BUS.addListener(this::forgetCampfires);
    }

    private void forgetCampfires(LevelEvent.Unload event) {
        // It only has campfires of the server
        if (event.getLevel() instanceof ServerLevel level) {
            Set<BlockEntity> campfires = ReflectionHelper.cast(CAMPFIRES.get());
            campfires.removeIf(campfire -> campfire.getLevel() == level);
        }
    }
}
