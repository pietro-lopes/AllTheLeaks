package dev.uncandango.alltheleaks.leaks.common.mods.evilcrawler;

import com.ir3dn4x.evilcrawler.Scent;
import com.ir3dn4x.evilcrawler.entity.CrawlerBrain;
import com.ir3dn4x.evilcrawler.entity.EvilCrawler;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.List;
import java.util.Set;

@Issue(modId = "evilcrawler", versionRange = "[1.0.4,)", suspects = { "com.ir3dn4x.evilcrawler.Scent#LEVELS",
        "com.ir3dn4x.evilcrawler.Scent#trails" }, description = "Updates the player in `CrawlerBrain#hunted`, `CrawlerBrain#closing` and `CrawlerBrain#grudge` after a respawn and removes it on logout. Removes the old player from `Scent#trails` too")
public class UntrackedIssue001 {
    public static final VarHandle HUNTED;
    public static final VarHandle CLOSING;
    public static final VarHandle GRUDGE;

    static {
        HUNTED = ReflectionHelper.getFieldFromClass(CrawlerBrain.class, "hunted", Entity.class, false);
        CLOSING = ReflectionHelper.getFieldFromClass(CrawlerBrain.class, "closing", Entity.class, false);
        GRUDGE = ReflectionHelper.getFieldFromClass(CrawlerBrain.class, "grudge", Entity.class, false);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(EvilCrawler.class, "all", MethodType.methodType(List.class, Level.class),
                true);
        ReflectionHelper.getMethodFromClass(Scent.class, "levels", MethodType.methodType(Set.class), true);
        ReflectionHelper.getMethodFromClass(Scent.class, "of", MethodType.methodType(Scent.class, ServerLevel.class),
                true);
        ReflectionHelper.getFieldFromClass(Scent.class, "trails", Set.class, false);
        ReflectionHelper.getFieldFromClass(Scent.Trail.class, "owner", Entity.class, false);
        ReflectionHelper.getFieldFromClass(Scent.Trail.class, "death", boolean.class, false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::updatePlayer);
        gameBus.addListener(this::removePlayer);
    }

    private void updatePlayer(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player)
            replace(player, false);
    }

    private void removePlayer(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player)
            replace(player, true);
    }

    // The crawlers forget a player that is not in their level anymore
    private static void replace(ServerPlayer player, boolean loggedOut) {
        for (var level : player.server.getAllLevels()) {
            var current = loggedOut ? null : level.getPlayerByUUID(player.getUUID());
            for (CrawlerBrain crawler : EvilCrawler.all(level)) {
                replace(HUNTED, crawler, player, current);
                replace(CLOSING, crawler, player, current);
                replace(GRUDGE, crawler, player, current);
            }
        }
        removeFromTrails(player, loggedOut);
    }

    // A trail of a removed entity is ignored like one without an owner, but the mod only drops it after some minutes
    private static void removeFromTrails(ServerPlayer player, boolean loggedOut) {
        for (var level : Scent.levels()) {
            for (var trail : Scent.of(level).trails) {
                if (!trail.death && trail.owner instanceof Player owner && (loggedOut || owner != player)
                        && owner.getUUID().equals(player.getUUID()))
                    trail.owner = null;
            }
        }
    }

    private static void replace(VarHandle field, CrawlerBrain crawler, ServerPlayer player, Player current) {
        if (field.get(crawler) instanceof Player held && held.getUUID().equals(player.getUUID()))
            field.set(crawler, current);
    }
}
