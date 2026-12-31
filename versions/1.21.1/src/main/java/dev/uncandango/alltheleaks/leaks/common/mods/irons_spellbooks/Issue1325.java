package dev.uncandango.alltheleaks.leaks.common.mods.irons_spellbooks;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(issueId = "#1325", modId = "irons_spellbooks", versionRange = "[1.21.1-3.16.2,)", description = "Updates the player at `ImmolateEffect#EFFECT_CREDIT` on clone, removes it on logout and clears the map when the server stops")
public class Issue1325 {
    public static final VarHandle EFFECT_CREDIT;

    static {
        EFFECT_CREDIT = ReflectionHelper.getFieldFromClass(
                ReflectionHelper.getClass("io.redspace.ironsspellbooks.effect.ImmolateEffect"),
                "EFFECT_CREDIT", Map.class, true);
    }

    public Issue1325() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::updateOnClone);
        gameBus.addListener(this::removeOnLogout);
        gameBus.addListener(this::clearOnServerStop);
    }

    // The effect of the victim still goes on, its damage belongs to the new player
    private void updateOnClone(PlayerEvent.Clone event) {
        credits().replaceAll((victim, attacker) -> attacker == event.getOriginal() ? event.getEntity() : attacker);
    }

    // Without an attacker the effect does its normal damage, like after the world was loaded again
    private void removeOnLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        credits().values().removeIf(attacker -> attacker == event.getEntity());
    }

    private void clearOnServerStop(ServerStoppedEvent event) {
        credits().clear();
    }

    private static Map<LivingEntity, Entity> credits() {
        return (Map<LivingEntity, Entity>) EFFECT_CREDIT.get();
    }
}
