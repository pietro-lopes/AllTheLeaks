package dev.uncandango.alltheleaks.leaks.common.mods.create;

import com.simibubi.create.content.equipment.extendoGrip.ExtendoGripItem;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

import java.lang.invoke.VarHandle;

@Issue(issueId = "#10070", modId = "create", versionRange = "[0.5.1.c,)", description = "Clears `ExtendoGripItem#lastActiveDamageSource` at the end of the tick, it is only used for the knockback of the same hit")
public class Issue10070 {
    public static final VarHandle LAST_DAMAGE;

    static {
        LAST_DAMAGE = ReflectionHelper.getFieldFromClass(ExtendoGripItem.class, "lastActiveDamageSource",
                DamageSource.class, true);
    }

    public Issue10070() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::clearLastDamage);
        gameBus.addListener(this::clearLastClientDamage);
    }

    private void clearLastDamage(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END)
            LAST_DAMAGE.set((DamageSource) null);
    }

    // The client keeps its hits too. The integrated server can be in the middle of one of its own, that is left alone
    private void clearLastClientDamage(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END)
            return;
        var damage = (DamageSource) LAST_DAMAGE.getVolatile();
        if (damage != null && (isClient(damage.getEntity()) || isClient(damage.getDirectEntity())))
            LAST_DAMAGE.compareAndSet(damage, (DamageSource) null);
    }

    private static boolean isClient(Entity entity) {
        return entity != null && entity.level().isClientSide();
    }
}
