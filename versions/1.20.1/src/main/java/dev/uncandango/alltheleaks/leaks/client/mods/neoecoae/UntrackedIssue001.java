package dev.uncandango.alltheleaks.leaks.client.mods.neoecoae;

import dev.uncandango.alltheleaks.annotation.Issue;
import dev.uncandango.alltheleaks.utils.ReflectionHelper;
import net.minecraft.world.entity.player.Player;

@Issue(modId = "neoecoae", versionRange = "[20.5.0,)", mixins = "main.NeoEcoAEModularUIMixin", suspects = {
        "mezz.jei.gui.recipes.lookups.IngredientLookupState#recipeCategories",
        "mezz.jei.library.recipes.PluginManager#plugins",
        "mezz.jei.library.recipes.RecipeManagerInternal#recipeCategories",
        "mezz.jei.library.recipes.RecipeManagerInternal#recipeMaps",
        "mezz.jei.library.recipes.collect.RecipeTypeDataMap#uidMap",
        "mezz.jei.library.runtime.JeiHelpers#recipeCategories" }, through = "neoecoae", description = "Updates `ModularUI#player` on client player clone. The recipes of multiblocks in JEI, and the last page that it has shown, hold it")
public class UntrackedIssue001 {
    static {
        // runtime integrity check
        ReflectionHelper.getFieldFromClass(ReflectionHelper.getClass(
                "cn.dancingsnow.neoecoae.platform.ui.runtime.gui.ui.ModularUI"), "player", Player.class, false);
    }
}
