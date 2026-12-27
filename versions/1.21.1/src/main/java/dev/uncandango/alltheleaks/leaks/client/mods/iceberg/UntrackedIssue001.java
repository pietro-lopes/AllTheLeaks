package dev.uncandango.alltheleaks.leaks.client.mods.iceberg;

import com.anthonyhilyard.iceberg.renderer.CustomItemRenderer;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.core.main.accessor.CustomItemRendererAccessor;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

@Issue(modId = "iceberg", versionRange = "[1.2.8,)", mixins = "main.accessor.CustomItemRendererAccessor", description = "Clears `CustomItemRenderer#armorStand/horse/wolf/entity` on client level unload")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        // The accessor is only applied when these fields exist
        ReflectionHelper.getFieldFromClass(CustomItemRenderer.class, "wolf", Wolf.class, true);
        ReflectionHelper.getFieldFromClass(CustomItemRenderer.class, "horse", Horse.class, true);
        ReflectionHelper.getFieldFromClass(CustomItemRenderer.class, "entity", Entity.class, true);
        ReflectionHelper.getFieldFromClass(CustomItemRenderer.class, "armorStand", ArmorStand.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::clearEntitiesOnLevelUnload);
    }

    private void clearEntitiesOnLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            CustomItemRendererAccessor.setWolf(null);
            CustomItemRendererAccessor.setHorse(null);
            CustomItemRendererAccessor.setEntity(null);
            CustomItemRendererAccessor.setArmorStand(null);
        }
    }

}
