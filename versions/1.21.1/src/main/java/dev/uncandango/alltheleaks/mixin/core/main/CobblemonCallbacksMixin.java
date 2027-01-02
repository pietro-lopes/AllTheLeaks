package dev.uncandango.alltheleaks.mixin.core.main;

import com.bedrockk.molang.runtime.value.MoValue;
import com.cobblemon.mod.common.CobblemonCallbacks;
import com.cobblemon.mod.common.api.events.Cancelable;
import dev.uncandango.alltheleaks.leaks.common.mods.cobblemon.UntrackedIssue002;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.Set;

@Mixin(value = CobblemonCallbacks.class, remap = false)
public class CobblemonCallbacksMixin {
    @Inject(method = "run", at = @At("HEAD"))
    private void atl$rememberFunctions(ResourceLocation event, Map<String, ? extends MoValue> context,
            Map<String, ?> functions, Cancelable cancelable, CallbackInfo ci) {
        try {
            UntrackedIssue002.rememberFunctions(context.keySet());
            UntrackedIssue002.rememberFunctions(functions.keySet());
            UntrackedIssue002.rememberFunctions(Set.of("cancel"));
            UntrackedIssue002.rememberPlayers(functions);
            UntrackedIssue002.rememberPlayers(context);
        } catch (LinkageError ignored) {
            // The integrity check of the issue failed, the game goes on without the fix
        }
    }
}
