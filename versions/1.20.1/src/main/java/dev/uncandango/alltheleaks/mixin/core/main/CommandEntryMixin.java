package dev.uncandango.alltheleaks.mixin.core.main;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.brigadier.ParseResults;
import net.minecraft.commands.CommandFunction;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.ServerFunctionManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(CommandFunction.CommandEntry.class)
public class CommandEntryMixin {
    @Shadow
    @Final
    private ParseResults<CommandSourceStack> parse;

    // Commands.mapSource sets the source on the parsed command itself, because CommandContextBuilder.withSource makes
    // no copy
    @WrapMethod(method = "execute(Lnet/minecraft/server/ServerFunctionManager;Lnet/minecraft/commands/CommandSourceStack;)I")
    private int atl$restoreSource(ServerFunctionManager functionManager, CommandSourceStack source,
            Operation<Integer> original) {
        var context = this.parse.getContext();
        var compiledWith = context.getSource();
        try {
            return original.call(functionManager, source);
        } finally {
            context.withSource(compiledWith);
        }
    }
}
