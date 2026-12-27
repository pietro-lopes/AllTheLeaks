package dev.uncandango.alltheleaks.leaks.common.mods.slotmachinemod;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import java.lang.invoke.VarHandle;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.LevelEvent;

@Issue(modId = "slotmachinemod", versionRange = "[1.2.2,)", description = "Clears `SlotMachineMenu#blockEntity` and `ServerSlotMachineMenu#blockEntity` when their level unloads")
public class UntrackedIssue001 {
    private static final VarHandle BLOCK_ENTITY = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("net.micaxs.slotmachine.screen.SlotMachineMenu"), "blockEntity",
            ReflectionHelper.getClass("net.micaxs.slotmachine.block.entity.SlotMachineBlockEntity"), true);
    private static final VarHandle SERVER_BLOCK_ENTITY = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("net.micaxs.slotmachine.screen.ServerSlotMachineMenu"), "blockEntity",
            ReflectionHelper.getClass("net.micaxs.slotmachine.block.entity.ServerSlotMachineBlockEntity"), true);

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearBlockEntities);
    }

    private void clearBlockEntities(LevelEvent.Unload event) {
        clear(BLOCK_ENTITY, event);
        clear(SERVER_BLOCK_ENTITY, event);
    }

    private static void clear(VarHandle handle, LevelEvent.Unload event) {
        var blockEntity = (BlockEntity) handle.get();
        if (blockEntity != null && blockEntity.getLevel() == event.getLevel())
            handle.set((Object) null);
    }
}
