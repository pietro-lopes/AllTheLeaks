package dev.uncandango.alltheleaks.leaks.client.mods.zeta;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.plugins.ATLJeiPlugin;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.common.NeoForge;
import org.violetmoon.zeta.Zeta;
import org.violetmoon.zeta.config.ConfigManager;
import org.violetmoon.zeta.mod.ZetaMod;
import org.violetmoon.zeta.util.zetalist.ZetaList;

import java.lang.invoke.MethodType;
import java.util.function.Consumer;

/** The mod adds its listeners again when JEI starts, under the same name */
@Issue(modId = "zeta", versionRange = "[1.1-41,)", extraModDep = "jei", extraModDepVersions = "*", config = "clearJeiPluginFields", configActivated = false, description = "Replaces the `jei_plugin` listener in `ConfigManager#onReloadListeners` when the JEI runtime becomes unavailable")
public class UntrackedIssue001 {
    private static final String LISTENER = "jei_plugin";

    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(ZetaMod.class, "ZETA", Zeta.class, true);
        ReflectionHelper.getFieldFromClass(Zeta.class, "configManager", ConfigManager.class, false);
        ReflectionHelper.getFieldFromClass(ZetaList.class, "INSTANCE", ZetaList.class, true);
        ReflectionHelper.getMethodFromClass(ZetaList.class, "getZetas", MethodType.methodType(Iterable.class), false);
        ReflectionHelper.getMethodFromClass(ConfigManager.class, "addOnReloadListener",
                MethodType.methodType(void.class, String.class, Consumer.class), false);
    }

    public UntrackedIssue001() {
        NeoForge.EVENT_BUS.addListener(this::onRuntimeUnavailable);
    }

    private void onRuntimeUnavailable(ATLJeiPlugin.RuntimeUnavailableEvent event) {
        clear(ZetaMod.ZETA);
        ZetaList.INSTANCE.getZetas().forEach(UntrackedIssue001::clear);
    }

    private static void clear(Zeta zeta) {
        zeta.configManager.addOnReloadListener(LISTENER, internals -> {
        });
    }
}
