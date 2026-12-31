package dev.uncandango.alltheleaks.leaks.client.mods.remains;

import dev.jonas.remains.client.BrutalityClient;
import dev.jonas.remains.client.MobLook;
import dev.jonas.remains.client.PuppetHooks;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "remains", versionRange = "[0.8.0,)", description = "Clears `ArmourLayers#stand`, the entities of old levels in `MobLook#PUPPETS` and the screen in `BrutalityClient` when the client level changes, and the last drawn entity of `PuppetHooks` also when it leaves the level")
public class UntrackedIssue001 {
    public static final VarHandle STAND;
    public static final VarHandle PUPPETS;
    public static final VarHandle TICKED;
    public static final VarHandle SHOWN;
    public static final VarHandle CREATE;
    public static final VarHandle POSED;
    public static final VarHandle DRAWN;

    static {
        // By name, the class is package-private
        STAND = ReflectionHelper.getFieldFromClass(
                ReflectionHelper.getClass("dev.jonas.remains.client.ArmourLayers"), "stand", ArmorStand.class, true);
        PUPPETS = ReflectionHelper.getFieldFromClass(MobLook.class, "PUPPETS", Map.class, true);
        TICKED = ReflectionHelper.getFieldFromClass(BrutalityClient.class, "ticked", CreateWorldScreen.class, true);
        SHOWN = ReflectionHelper.getFieldFromClass(BrutalityClient.class, "shown", CreateWorldScreen.class, true);
        CREATE = ReflectionHelper.getFieldFromClass(BrutalityClient.class, "create", Button.class, true);
        POSED = ReflectionHelper.getFieldFromClass(PuppetHooks.class, "posed", Entity.class, true);
        DRAWN = ReflectionHelper.getFieldFromClass(PuppetHooks.class, "drawn", Entity.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clear);
        gameBus.addListener(this::clearDrawn);
    }

    @SuppressWarnings("unchecked")
    private void clear(UpdateableLevel.RenderEnginesUpdated event) {
        STAND.set((ArmorStand) null);
        // Null is what could not be created
        ((Map<?, LivingEntity>) PUPPETS.get()).values().removeIf(
                entity -> entity != null && entity.level() != event.getLevel());
        TICKED.set((CreateWorldScreen) null);
        SHOWN.set((CreateWorldScreen) null);
        CREATE.set((Button) null);
        POSED.set((Entity) null);
        DRAWN.set((Entity) null);
    }

    // They are only replaced once another living entity is drawn
    private void clearDrawn(EntityLeaveLevelEvent event) {
        if (!event.getLevel().isClientSide())
            return;
        if (POSED.get() == event.getEntity())
            POSED.set((Entity) null);
        if (DRAWN.get() == event.getEntity())
            DRAWN.set((Entity) null);
    }
}
