package dev.uncandango.alltheleaks.leaks.common.mods.irons_restrictions;

import com.relimer.ironsrestrictions.network.RarityData;
import com.relimer.ironsrestrictions.network.spells.SyncedRarityData;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;

@Issue(modId = "irons_restrictions", versionRange = "[1.20.1-1.1.1,)", description = "Updates `SyncedRarityData#livingEntity` on player clone. The mod copies the data of the old player with the player in it", suspects = {
        "com.relimer.ironsrestrictions.player.PlayerRarityProvider#playerRarityData",
        "com.relimer.ironsrestrictions.player.PlayerRarityProvider#optional" })
public class UntrackedIssue001 {
    public static final VarHandle LIVING_ENTITY;

    static {
        LIVING_ENTITY = ReflectionHelper.getFieldFromClass(SyncedRarityData.class, "livingEntity", LivingEntity.class,
                false);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(RarityData.class, "getPlayerRarityData",
                MethodType.methodType(RarityData.class, LivingEntity.class), true);
        ReflectionHelper.getMethodFromClass(RarityData.class, "getSyncedData",
                MethodType.methodType(SyncedRarityData.class), false);
    }

    public UntrackedIssue001() {
        // After the mod has copied it
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, this::updatePlayer);
    }

    private void updatePlayer(PlayerEvent.Clone event) {
        if (event.getEntity() instanceof ServerPlayer player)
            LIVING_ENTITY.set(RarityData.getPlayerRarityData(player).getSyncedData(), (LivingEntity) player);
    }
}
