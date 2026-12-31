package dev.uncandango.alltheleaks.leaks.client.mods.geckolib;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import software.bernie.geckolib.core.molang.LazyVariable;

import java.lang.invoke.MethodType;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

@Issue(modId = "geckolib", versionRange = "[4.4.8,)", mixins = { "main.GeoModelMixin", "main.LazyVariableMixin",
        "main.GeoArmorRendererMixin" }, description = "Keeps only the numbers of the variables in `MolangParser#VARIABLES` after each frame. The lambdas that mods and GeckoLib set there held the last animated entity, and clears `GeoArmorRenderer#currentEntity` and `GeoArmorRenderer#currentStack` on client level update", suspects = {
                "software.bernie.geckolib.core.molang.MolangParser#VARIABLES",
                "software.bernie.geckolib.core.molang.LazyVariable#valueSupplier" })
public class UntrackedIssue001 {
    private static final Set<LazyVariable> CHANGED = Collections.newSetFromMap(new IdentityHashMap<>());
    private static int animating;

    static {
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(LazyVariable.class, "get", MethodType.methodType(double.class), false);
        ReflectionHelper.getMethodFromClass(LazyVariable.class, "set",
                MethodType.methodType(void.class, double.class), false);
    }

    public UntrackedIssue001() {
        var gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(this::keepOnlyValues);
    }

    public static void startAnimating() {
        if (RenderSystem.isOnRenderThread())
            animating++;
    }

    public static void stopAnimating() {
        if (RenderSystem.isOnRenderThread() && animating > 0)
            animating--;
    }

    /**
     * Only for what is set while a model is animated, that is set again for each animatable. What a mod sets once, for
     * example when the game starts, has to stay as it is
     */
    public static void onSet(LazyVariable variable) {
        if (animating > 0 && RenderSystem.isOnRenderThread())
            CHANGED.add(variable);
    }

    // The animations of this frame are done, they could read the live values until now
    private void keepOnlyValues(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.END)
            return;
        animating = 0;
        for (var variable : CHANGED) {
            double value;
            try {
                value = variable.get();
            } catch (RuntimeException e) {
                value = 0;
            }
            variable.set(value);
        }
        CHANGED.clear();
    }
}
