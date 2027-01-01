package dev.uncandango.alltheleaks.mixin.core.accessor;

import com.alaharranhonor.sweconm.economy.Bank;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = Bank.class, remap = false)
public interface BankAccessor {
    @Mutable
    @Accessor("level")
    void setLevel(Level level);
}
