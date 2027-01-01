package dev.uncandango.alltheleaks.leaks.client.mods.elytratrims;

import dev.kikugie.elytratrims.client.render.ETItemRenderer;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.VarHandle;

@Issue(modId = "elytratrims", versionRange = "[3.0.0,)", description = "Clears `ETItemRenderer#dummy` when the client level changes")
public class UntrackedIssue001 {
    public static final VarHandle DUMMY;

    static {
        DUMMY = ReflectionHelper.getFieldFromClass(ETItemRenderer.class, "dummy", ArmorStand.class, true);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearDummy);
    }

    // It is made again for the new level when an elytra is drawn
    private void clearDummy(UpdateableLevel.RenderEnginesUpdated event) {
        DUMMY.set((ArmorStand) null);
    }
}
