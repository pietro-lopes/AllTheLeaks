package dev.uncandango.alltheleaks.leaktest;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.runtime.IJeiRuntime;
//? if <=1.21.1 {
/*import net.minecraft.resources.ResourceLocation;
*///?} else {
import net.minecraft.resources.Identifier;
//?}

import java.util.List;

/** Only used when JEI is there, which finds this class by its annotation */
@JeiPlugin
public class JeiRecipes implements IModPlugin {
    private static IJeiRuntime runtime;
    /** How often JEI has started, it does so again after each reload */
    static int starts;

    //? if <=1.20.1 {
    /*@Override
    public ResourceLocation getPluginUid() {
        return new ResourceLocation("atlleaktest", "recipes");
    }
    *///?} else if <=1.21.1 {
    /*@Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath("atlleaktest", "recipes");
    }
    *///?} else {
    @Override
    public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath("atlleaktest", "recipes");
    }
    //?}

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        starts++;
        runtime = jeiRuntime;
    }

    // Otherwise this would be a leak of its own
    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
    }

    static boolean isReady() {
        return runtime != null;
    }

    static List<String> categories() {
        return runtime.getRecipeManager().createRecipeCategoryLookup().get().map(JeiRecipes::id).sorted().toList();
    }

    /** Opens the first page of a category */
    static void show(String id) {
        var category = runtime.getRecipeManager().createRecipeCategoryLookup().get().filter(
                candidate -> id(candidate).equals(id)).findFirst().orElseThrow();
        runtime.getRecipesGui().showTypes(List.of(category.getRecipeType()));
    }

    private static String id(IRecipeCategory<?> category) {
        return category.getRecipeType().getUid().toString();
    }
}
