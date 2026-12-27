package dev.uncandango.alltheleaks.leaks.client.mods.physicsmod;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.layers.CapeLayer;

import java.lang.invoke.VarHandle;

@Issue(modId = "physicsmod", versionRange = "[3.0.20,)", mixins = "main.CapeLayerMixin", description = "Clears the last rendered player that the mod adds to `CapeLayer#player` on level update")
public class UntrackedIssue001 {
    // Added by a mixin of the mod
    private static final VarHandle PLAYER = ReflectionHelper.getFieldFromClass(CapeLayer.class, "player",
            AbstractClientPlayer.class, false);

    public static void clearPlayer(CapeLayer layer) {
        PLAYER.set(layer, (AbstractClientPlayer) null);
    }
}
