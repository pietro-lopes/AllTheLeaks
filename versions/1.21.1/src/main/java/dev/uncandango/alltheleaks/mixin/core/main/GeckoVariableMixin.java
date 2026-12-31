package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.leaks.client.mods.geckolib.UntrackedIssue001;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import software.bernie.geckolib.loading.math.value.Variable;

@Mixin(value = Variable.class, remap = false)
public class GeckoVariableMixin {
    @Inject(method = "set(Ljava/util/function/DoubleSupplier;)V", at = @At("RETURN"))
    private void atl$onSet(CallbackInfo ci) {
        try {
            UntrackedIssue001.onSet((Variable) (Object) this);
        } catch (LinkageError ignored) {
        }
    }
}
