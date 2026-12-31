package dev.uncandango.alltheleaks.leaks.common.mods.create;

import com.simibubi.create.content.equipment.extendoGrip.ExtendoGripItem;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.damagesource.DamageSource;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.lang.invoke.VarHandle;

@Issue(issueId = "#10070", modId = "create", versionRange = "[6.0.0,)", description = "Clears `ExtendoGripItem#lastActiveDamageSource` at the end of the server tick, it is only used for the knockback of the same hit")
public class Issue10070 {
    public static final VarHandle LAST_DAMAGE;

    static {
        LAST_DAMAGE = ReflectionHelper.getFieldFromClass(ExtendoGripItem.class, "lastActiveDamageSource",
                DamageSource.class, true);
    }

    public Issue10070() {
        NeoForge.EVENT_BUS.addListener(this::clearLastDamage);
    }

    private void clearLastDamage(ServerTickEvent.Post event) {
        LAST_DAMAGE.set((DamageSource) null);
    }
}
