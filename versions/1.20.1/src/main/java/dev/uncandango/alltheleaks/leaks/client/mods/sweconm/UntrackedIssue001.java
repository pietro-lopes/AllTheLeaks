package dev.uncandango.alltheleaks.leaks.client.mods.sweconm;

import com.alaharranhonor.sweconm.client.economy.ClientEconomy;
import com.alaharranhonor.sweconm.economy.Bank;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.mixin.core.accessor.BankAccessor;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;

@Issue(modId = "sweconm", versionRange = "[1.0.0,)", mixins = "accessor.BankAccessor", suspects = "com.alaharranhonor.sweconm.client.economy.ClientEconomy#bank", description = "Updates `Bank#level` of `ClientEconomy#instance` on client level update, and clears `ClientEconomy#instance` when the player leaves the world")
public class UntrackedIssue001 {
    private static final VarHandle INSTANCE;

    static {
        INSTANCE = ReflectionHelper.getFieldFromClass(ClientEconomy.class, "instance", ClientEconomy.class, true);
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(ClientEconomy.class, "getBank", MethodType.methodType(Bank.class), false);
        ReflectionHelper.getFieldFromClass(Bank.class, "level", Level.class, false);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::updateLevel);
    }

    private void updateLevel(UpdateableLevel.RenderEnginesUpdated event) {
        var economy = (ClientEconomy) INSTANCE.get();
        if (economy == null)
            return;
        if (event.getLevel() == null) {
            // The server sends the accounts again at the next login
            INSTANCE.set((ClientEconomy) null);
        } else {
            // The accounts stay, the server does not send them after a change of the dimension
            ((BankAccessor) economy.getBank()).setLevel(event.getLevel());
        }
    }
}
