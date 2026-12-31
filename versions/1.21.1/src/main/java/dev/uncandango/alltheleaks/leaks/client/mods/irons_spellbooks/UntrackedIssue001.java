package dev.uncandango.alltheleaks.leaks.client.mods.irons_spellbooks;

import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.api.layered.modifier.AbstractModifier;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import io.redspace.ironsspellbooks.api.spells.SpellAnimations;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.Optional;
import java.util.function.BiFunction;

@Issue(modId = "irons_spellbooks", versionRange = "[1.21.1-3.15.4,1.21.1-4.0.0)", description = "Replaces `IronsAdjustmentModifier#INSTANCE` with an empty one when its player leaves and when the client level changes. It holds them with `IronsAdjustmentModifier#transformFunction`, `AbstractModifier#anim` and `AbstractModifier#host`")
public class UntrackedIssue001 {
    public static final VarHandle INSTANCE;
    public static final VarHandle HOST;
    public static final MethodHandle CONSTRUCTOR;

    static {
        var clazz = ReflectionHelper.getClass("io.redspace.ironsspellbooks.render.animation.IronsAdjustmentModifier");
        INSTANCE = ReflectionHelper.getFieldFromClass(clazz, "INSTANCE", clazz, true);
        HOST = ReflectionHelper.getFieldFromClass(AbstractModifier.class, "host", ModifierLayer.class, false);
        CONSTRUCTOR = ReflectionHelper.getConstructorFromClass(clazz, BiFunction.class);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(PlayerAnimationAccess.PlayerAssociatedAnimationData.class, "get",
                MethodType.methodType(IAnimation.class, ResourceLocation.class), false);
        ReflectionHelper.getMethodFromClass(PlayerAnimationAccess.class, "getPlayerAssociatedData",
                MethodType.methodType(PlayerAnimationAccess.PlayerAssociatedAnimationData.class,
                        AbstractClientPlayer.class),
                true);
        ReflectionHelper.getFieldFromClass(SpellAnimations.class, "ANIMATION_RESOURCE", ResourceLocation.class, true);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::replaceOnLevelUpdate);
        gameBus.addListener(this::replaceOnPlayerLeave);
    }

    // The player of the new level is created after this and sets its own
    private void replaceOnLevelUpdate(UpdateableLevel.RenderEnginesUpdated event) {
        replace();
    }

    private void replaceOnPlayerLeave(EntityLeaveLevelEvent event) {
        if (!event.getLevel().isClientSide() || !(event.getEntity() instanceof AbstractClientPlayer player))
            return;
        var instance = (AbstractModifier) INSTANCE.get();
        if (instance == null)
            return;
        var layer = PlayerAnimationAccess.getPlayerAssociatedData(player).get(SpellAnimations.ANIMATION_RESOURCE);
        if (layer != null && layer == (ModifierLayer<?>) HOST.get(instance)) {
            replace();
        }
    }

    // Not null, the animations of the other players use it without a check
    private static void replace() {
        if ((AbstractModifier) INSTANCE.get() == null)
            return;
        BiFunction<String, Float, Optional<?>> noChange = (part, partialTick) -> Optional.empty();
        try {
            INSTANCE.set(CONSTRUCTOR.invoke(noChange));
        } catch (Throwable e) {
            AllTheLeaks.LOGGER.error("Failed to replace IronsAdjustmentModifier#INSTANCE", e);
        }
    }
}
