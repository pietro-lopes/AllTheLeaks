package dev.uncandango.alltheleaks.diag.common.mods.minecraft;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Pair;
import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.mixin.core.main.IngredientMixin;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.HashSet;

public final class DumpIngredientDuplicates {

    public static int execute(CommandSourceStack source) {
        Multimap<JsonElement, Pair<Ingredient, ResourceLocation>> recipeJsonToIngredientMap = HashMultimap.create();
        source.getRecipeManager().getRecipes().forEach(recipe -> {
            var ingredients = recipe.getIngredients();
            for (Ingredient ingredient : ingredients) {
                var jsonElement = ingredient.toJson();
                var recipeId = recipe.getId();
                var key = Pair.of(ingredient, recipeId);
                recipeJsonToIngredientMap.put(jsonElement, key);
            }
        });

        recipeJsonToIngredientMap.asMap().forEach((key, value) -> {
            var innerIngredientSet = new HashSet<Ingredient>();
            value.forEach(pair -> innerIngredientSet.add(pair.getFirst()));
            if (innerIngredientSet.size() > 1) {
                AllTheLeaks.LOGGER.warn("Ingredients with the same json: {}", key);
                innerIngredientSet.forEach(ingredient -> {
                    AllTheLeaks.LOGGER.warn("  - {}", ingredient);
                    if (ingredient.isVanilla()) {
                        if (ingredient instanceof IngredientMixin.IngredientAccessor accessor) {
                            for (var ivalue : accessor.getValues()) {
                                if (ivalue instanceof IngredientMixin.ItemValueAccessor iv) {
                                    var is = iv.getItem();
                                    AllTheLeaks.LOGGER.warn("    - {} - {}",
                                            is.getItemHolder().unwrapKey().get().location(), is.getTag());
                                }
                                if (ivalue instanceof Ingredient.TagValue tv) {
                                    AllTheLeaks.LOGGER.warn("    - {}", tv.serialize());
                                }
                            }
                        }
                    }
                });
            }
        });
        return 1;
    }
}
