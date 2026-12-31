package dev.uncandango.alltheleaks.leaks.client.mods.munch;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

import java.lang.invoke.VarHandle;
import java.util.Arrays;

@Issue(modId = "munch", versionRange = "[1.0.6+mc1.20.1,)", description = "Clears `Hook#ENTITIES` and `Hook#STACKS` after a frame when an item is still in there. The mod misses the end of the rendering when another mod cancels it")
public class UntrackedIssue001 {
    public static final VarHandle ENTITIES;
    public static final VarHandle STACKS;
    public static final VarHandle DEPTH;

    static {
        var hook = ReflectionHelper.getClass("dev.munch.client.Hook");
        ENTITIES = ReflectionHelper.getFieldFromClass(hook, "ENTITIES", LivingEntity[].class, true);
        STACKS = ReflectionHelper.getFieldFromClass(hook, "STACKS", ItemStack[].class, true);
        DEPTH = ReflectionHelper.getFieldFromClass(hook, "depth", int.class, true);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearUnfinished);
    }

    // No item is being rendered at the end of the frame
    private void clearUnfinished(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.END || (int) DEPTH.get() == 0)
            return;
        DEPTH.set(0);
        Arrays.fill((LivingEntity[]) ENTITIES.get(), null);
        Arrays.fill((ItemStack[]) STACKS.get(), null);
    }
}
