package dev.uncandango.alltheleaks.leaks.client.mods.hexcasting;

import at.petrak.hexcasting.common.recipe.ingredient.brainsweep.BrainsweepeeIngredient;
import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraftforge.common.MinecraftForge;

import java.lang.invoke.VarHandle;
import java.util.Map;

@Issue(modId = "hexcasting", versionRange = "[0.11.4,)", description = "Clears `BrainsweepeeIngredient#cachedExampleEntity` on client level update")
public class UntrackedIssue001 {
    public static final VarHandle CACHED_EXAMPLE_ENTITY;

    static {
        CACHED_EXAMPLE_ENTITY = ReflectionHelper.getFieldFromClass(BrainsweepeeIngredient.class, "cachedExampleEntity",
                Map.class, true);
    }

    public UntrackedIssue001() {
        MinecraftForge.EVENT_BUS.addListener(this::clearExampleEntities);
    }

    private void clearExampleEntities(UpdateableLevel.RenderEnginesUpdated event) {
        ((Map<?, ?>) CACHED_EXAMPLE_ENTITY.get()).clear();
    }
}
