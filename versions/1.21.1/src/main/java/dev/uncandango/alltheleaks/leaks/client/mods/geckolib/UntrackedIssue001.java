package dev.uncandango.alltheleaks.leaks.client.mods.geckolib;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.NeoForge;
import software.bernie.geckolib.loading.math.value.Variable;

import java.lang.invoke.MethodType;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

@Issue(modId = "geckolib", versionRange = "[4.6,)", mixins = { "main.GeoModelMixin",
        "main.GeckoVariableMixin" }, description = "Keeps only the numbers of the variables in `MolangQueries#VARIABLES` after each frame. The lambdas that mods and GeckoLib set there held the last animated entity", suspects = {
                "software.bernie.geckolib.loading.math.MolangQueries#VARIABLES",
                "software.bernie.geckolib.loading.math.value.Variable#value" })
public class UntrackedIssue001 {
    private static final Set<Variable> CHANGED = Collections.newSetFromMap(new IdentityHashMap<>());
    private static int animating;

    static {
        // runtime integrity check
        ReflectionHelper.getMethodFromClass(Variable.class, "value", MethodType.methodType(AtomicReference.class),
                false);
        ReflectionHelper.getMethodFromClass(Variable.class, "set", MethodType.methodType(void.class, double.class),
                false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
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
    public static void onSet(Variable variable) {
        if (animating > 0 && RenderSystem.isOnRenderThread())
            CHANGED.add(variable);
    }

    // The animations of this frame are done, they could read the live values until now
    private void keepOnlyValues(RenderFrameEvent.Post event) {
        animating = 0;
        for (var variable : CHANGED) {
            double value;
            // Not with get(), it logs an error when the variable is for another kind of animatable
            try {
                value = variable.value().get().getAsDouble();
            } catch (RuntimeException e) {
                value = 0;
            }
            variable.set(value);
        }
        CHANGED.clear();
    }
}
