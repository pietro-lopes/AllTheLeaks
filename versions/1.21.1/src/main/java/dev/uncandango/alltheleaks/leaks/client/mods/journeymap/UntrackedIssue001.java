package dev.uncandango.alltheleaks.leaks.client.mods.journeymap;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.core.main.accessor.EntityComparatorAccessor;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import journeymap.client.model.EntityHelper;

import java.lang.invoke.VarHandle;

@Issue(modId = "journeymap", versionRange = "[1.21.1-6.0.0-beta.28,1.21.1-6.0.0-beta.32]", mixins = {
        "main.accessor.EntityComparatorAccessor",
        "main.EntityHelperMixin" }, description = "Clears `EntityDistanceComparator#player` and `EntityDTODistanceComparator#player` after usage")
public class UntrackedIssue001 {
    private static final VarHandle entityDistanceComparator;
    private static final VarHandle entityDTODistanceComparator;
    private static final Class<?> edcClass;
    private static final Class<?> edtoClass;

    static {
        edcClass = ReflectionHelper.getPrivateClass(EntityHelper.class,
                "journeymap.client.model.EntityHelper$EntityDistanceComparator");
        edtoClass = ReflectionHelper.getPrivateClass(EntityHelper.class,
                "journeymap.client.model.EntityHelper$EntityDTODistanceComparator");
        entityDistanceComparator = ReflectionHelper.getFieldFromClass(EntityHelper.class, "entityDistanceComparator",
                edcClass, true);
        entityDTODistanceComparator = ReflectionHelper.getFieldFromClass(EntityHelper.class,
                "entityDTODistanceComparator", edtoClass, true);
    }

    public static void clearPlayerFromComparator() {
        var edc = ReflectionHelper.getFieldValue(entityDistanceComparator);
        if (edc instanceof EntityComparatorAccessor accessor) {
            accessor.atl$setPlayer(null);
        }
    }

    public static void clearPlayerFromDTOComparator() {
        var edtoc = ReflectionHelper.getFieldValue(entityDTODistanceComparator);
        if (edtoc instanceof EntityComparatorAccessor accessor) {
            accessor.atl$setPlayer(null);
        }
    }
}
