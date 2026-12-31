package dev.uncandango.alltheleaks.mixin.core.main;

import dev.uncandango.alltheleaks.mixin.Trackable;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Commands.class)
public class CommandsMixin implements Trackable {
    @Override
    public Class<?> atl$getBaseClass() {
        return Commands.class;
    }
}
