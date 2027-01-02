package dev.uncandango.alltheleaks.leaks.common.mods.thematic;

import bond.thematic.api.content.ability.event.HookFacts;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.player.Player;

import java.lang.invoke.VarHandle;

@Issue(modId = "thematic", versionRange = "[1.7.3,)", mixins = "main.HookFactsMixin", description = "Clears `HookFacts$Swing#player` when the swing ends", suspects = "bond.thematic.api.content.ability.event.HookFacts$Swing#player")
public class UntrackedIssue002 {
    public static final VarHandle SWINGING;
    public static final VarHandle DEPTH;
    public static final VarHandle PLAYER;

    static {
        var swing = ReflectionHelper.getPrivateClass(HookFacts.class,
                "bond.thematic.api.content.ability.event.HookFacts$Swing");
        SWINGING = ReflectionHelper.getFieldFromClass(HookFacts.class, "SWINGING", ThreadLocal.class, true);
        DEPTH = ReflectionHelper.getFieldFromClass(swing, "depth", int.class, false);
        PLAYER = ReflectionHelper.getFieldFromClass(swing, "player", Player.class, false);
    }

    // The mod only uses the player while the depth is above 0
    public static void clearPlayer() {
        Object swing = ((ThreadLocal<?>) SWINGING.get()).get();
        if ((int) DEPTH.get(swing) == 0)
            PLAYER.set(swing, (Player) null);
    }
}
