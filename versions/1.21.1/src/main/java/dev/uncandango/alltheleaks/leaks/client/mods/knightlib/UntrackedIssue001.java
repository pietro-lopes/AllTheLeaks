package dev.uncandango.alltheleaks.leaks.client.mods.knightlib;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.mixin.UpdateableLevel;
import dev.uncandango.alltheleaks.plugins.ATLJeiPlugin;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import dev.xylonity.knightlib.common.entity.projectile.GreatChaliceStartsetRing;
import dev.xylonity.knightlib.compat.jei.category.ChaliceFillingRecipeCategory;
import mezz.jei.api.recipe.IRecipeCategoriesLookup;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.common.Internal;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

@Issue(modId = "knightlib", versionRange = "[2.2.0,)", extraModDep = "jei", extraModDepVersions = "*", description = "Clears `ChaliceFillingRecipeCategory#cachedEntity` when the client level changes and when the JEI runtime becomes unavailable")
public class UntrackedIssue001 {
    public static final VarHandle CACHED_ENTITY;

    static {
        CACHED_ENTITY = ReflectionHelper.getFieldFromClass(ChaliceFillingRecipeCategory.class, "cachedEntity",
                GreatChaliceStartsetRing.class, false);
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(ChaliceFillingRecipeCategory.class, "TYPE", RecipeType.class, true);
        ReflectionHelper.getMethodFromClass(Internal.class, "getJeiRuntime", MethodType.methodType(IJeiRuntime.class),
                true);
        ReflectionHelper.getMethodFromClass(IJeiRuntime.class, "getRecipeManager",
                MethodType.methodType(IRecipeManager.class), false);
        ReflectionHelper.getMethodFromClass(IRecipeManager.class, "createRecipeCategoryLookup",
                MethodType.methodType(IRecipeCategoriesLookup.class), false);
        ReflectionHelper.getMethodFromClass(IRecipeCategoriesLookup.class, "limitTypes",
                MethodType.methodType(IRecipeCategoriesLookup.class, Collection.class), false);
        ReflectionHelper.getMethodFromClass(IRecipeCategoriesLookup.class, "includeHidden",
                MethodType.methodType(IRecipeCategoriesLookup.class), false);
        ReflectionHelper.getMethodFromClass(IRecipeCategoriesLookup.class, "get", MethodType.methodType(Stream.class),
                false);
    }

    public UntrackedIssue001() {
        var gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(this::onLevelChange);
        gameBus.addListener(this::onRuntimeUnavailable);
    }

    private void onLevelChange(UpdateableLevel.RenderEnginesUpdated event) {
        clearCachedEntity();
    }

    // JEI stops before the level is gone, and other mods can hold its old categories
    private void onRuntimeUnavailable(ATLJeiPlugin.RuntimeUnavailableEvent event) {
        clearCachedEntity();
    }

    // The category makes a new one when it is shown again
    private void clearCachedEntity() {
        IJeiRuntime runtime;
        try {
            runtime = Internal.getJeiRuntime();
        } catch (IllegalStateException e) {
            // Newer versions throw this when JEI is not running
            return;
        }
        if (runtime == null)
            return;
        runtime.getRecipeManager().createRecipeCategoryLookup().limitTypes(List.of(ChaliceFillingRecipeCategory.TYPE))
                .includeHidden().get().forEach(category -> {
                    if (category instanceof ChaliceFillingRecipeCategory chalice)
                        CACHED_ENTITY.set(chalice, (GreatChaliceStartsetRing) null);
                });
    }
}
