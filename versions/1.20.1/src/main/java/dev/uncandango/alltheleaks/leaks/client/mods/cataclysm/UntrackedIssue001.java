package dev.uncandango.alltheleaks.leaks.client.mods.cataclysm;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import java.lang.invoke.VarHandle;

@Issue(modId = "cataclysm", versionRange = "[3.31,)", mixins = "main.WadjetModelMixin", description = "Clears the tail of the last rendered entity of `Wadjet_Model` on level update")
public class UntrackedIssue001 {
    private static final VarHandle TAIL = ReflectionHelper.getFieldFromClass(
            ReflectionHelper.getClass("com.github.L_Ender.cataclysm.client.model.entity.Wadjet_Model"), "tail",
            ReflectionHelper.getClass("com.github.L_Ender.lionfishapi.client.model.tools.DynamicChain"), false);

    public static void clearTail(Object model) {
        TAIL.set(model, (Object) null);
    }
}
