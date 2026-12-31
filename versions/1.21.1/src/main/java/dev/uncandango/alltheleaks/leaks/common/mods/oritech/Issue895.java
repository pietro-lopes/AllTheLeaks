package dev.uncandango.alltheleaks.leaks.common.mods.oritech;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import rearth.oritech.block.blocks.augmenter.AugmentApplicationBlock;
import rearth.oritech.init.BlockContent;

import java.lang.invoke.VarHandle;
import java.util.HashMap;

@Issue(issueId = "#895", modId = "oritech", versionRange = "[0.17.3,)", description = "Removes the player from `AugmentApplicationBlock#lastContact` and `AugmentApplicationBlock#lastTeleportedPlayer` on clone and logout")
public class Issue895 {
    public static final VarHandle LAST_CONTACT;

    static {
        LAST_CONTACT = ReflectionHelper.getFieldFromClass(AugmentApplicationBlock.class, "lastContact", HashMap.class,
                false);
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(AugmentApplicationBlock.class, "lastTeleportedPlayer", Tuple.class, true);
        ReflectionHelper.getFieldFromClass(BlockContent.class, "AUGMENT_APPLICATION_BLOCK", Block.class, true);
    }

    public Issue895() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::removeOnClone);
        gameBus.addListener(this::removeOnLogout);
    }

    // The new player gets the same id and is equal to the old one, the map would keep the old one as the key
    private void removeOnClone(PlayerEvent.Clone event) {
        remove(event.getOriginal());
    }

    private void removeOnLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        remove(event.getEntity());
    }

    private static void remove(Player player) {
        var block = (AugmentApplicationBlock) BlockContent.AUGMENT_APPLICATION_BLOCK;
        ((HashMap<Player, Long>) LAST_CONTACT.get(block)).remove(player);
        var last = AugmentApplicationBlock.lastTeleportedPlayer;
        if (last != null && last.getB() == player) {
            AugmentApplicationBlock.lastTeleportedPlayer = null;
        }
    }
}
