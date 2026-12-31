package dev.uncandango.alltheleaks.feature.client.mods.jei;

import dev.uncandango.alltheleaks.AllTheLeaks;
import dev.uncandango.alltheleaks.annotation.Issue;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.recipe.category.IRecipeCategory;
//? if forge {
/*import net.minecraftforge.fml.ModList;
*///?} else {
import net.neoforged.fml.ModList;
//?}
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Sets the fields to null in which the plugins of other mods keep what belongs to a JEI that has stopped, such as its
 * runtime. This is done for the plugins and for the classes next to them that have "jei" in their name. Lists of recipe
 * categories in the plugins are emptied. The plugins of JEI only lose their categories, which cache objects of other mods.
 */
@Issue(modId = "jei", issueId = "Clear JEI Plugin Fields", versionRange = "*", mixins = {
        "main.JeiStarterMixin" }, config = "clearJeiPluginFields", configActivated = false, description = "Clears the fields of the JEI plugins that hold a JEI that has stopped")
public class ClearPluginFields {
    private static final String JEI = "mezz.jei.";
    // Constants such as recipe types, they are the same in every JEI
    private static final String JEI_API = "mezz.jei.api.";

    // What the mods set before the first start of JEI, they never set it again
    @Nullable
    private static Set<String> initialFields;
    // Looked up the first time that JEI stops
    @Nullable
    private static List<Field> staticFields;

    /** Before the plugins are called. Their classes are already loaded, the other ones are not looked at so early */
    public static void rememberInitial(List<IModPlugin> plugins) {
        if (initialFields != null)
            return;
        initialFields = new HashSet<>();
        for (var plugin : plugins) {
            for (var field : findFields(plugin.getClass(), true))
                rememberInitial(field, null);
            for (var field : findFields(plugin.getClass(), false))
                rememberInitial(field, plugin);
        }
    }

    private static void rememberInitial(Field field, @Nullable Object owner) {
        try {
            var value = field.get(owner);
            if (value != null && !(value instanceof Collection<?> values && values.isEmpty()))
                initialFields.add(name(field));
        } catch (Exception | LinkageError e) {
            AllTheLeaks.LOGGER.debug("Could not read {}", field, e);
            initialFields.add(name(field));
        }
    }

    private static String name(Field field) {
        return field.getDeclaringClass().getName() + "#" + field.getName();
    }

    /** After all plugins were told that the runtime is gone, some of them still use these fields for that */
    public static void clear(List<IModPlugin> plugins) {
        if (initialFields == null)
            return;
        if (staticFields == null)
            staticFields = findStaticFields(plugins);
        var cleared = new ArrayList<String>();
        for (var field : staticFields)
            clear(field, null, cleared);
        for (var plugin : plugins) {
            for (var field : findFields(plugin.getClass(), false))
                clear(field, plugin, cleared);
        }
        if (!cleared.isEmpty())
            AllTheLeaks.LOGGER.info("Cleared {} fields of JEI plugins: {}", cleared.size(), String.join(", ", cleared));
    }

    private static void clear(Field field, @Nullable Object owner, List<String> cleared) {
        try {
            var value = field.get(owner);
            if (value == null || initialFields.contains(name(field)))
                return;
            if (value instanceof Collection<?> values) {
                if (values.isEmpty() || !values.stream().allMatch(o -> o != null && belongsToSession(o.getClass())))
                    return;
                values.clear();
            } else {
                if (!belongsToSession(value.getClass()))
                    return;
                field.set(owner, null);
            }
            cleared.add(name(field));
        } catch (Exception | LinkageError e) {
            AllTheLeaks.LOGGER.debug("Could not clear {}", field, e);
        }
    }

    // Only a running JEI hands out objects of its own classes that are not part of the API. The recipe categories of the
    // mods hold them too, new ones are made each time that JEI starts
    private static boolean belongsToSession(Class<?> clazz) {
        return clazz.getName().startsWith(JEI)
                ? !clazz.getName().startsWith(JEI_API)
                : IRecipeCategory.class.isAssignableFrom(clazz);
    }

    private static boolean canHoldSession(Class<?> type) {
        // Types of recipes and ingredients are constants, also when their class is not part of the API
        if (type.getName().startsWith(JEI))
            return !type.getSimpleName().endsWith("RecipeType") && !IIngredientType.class.isAssignableFrom(type);
        return IRecipeCategory.class.isAssignableFrom(type);
    }

    private static boolean isOther(Class<?> clazz) {
        return !clazz.getName().startsWith(JEI) && !clazz.getName().startsWith("dev.uncandango.alltheleaks.");
    }

    private static List<Field> findStaticFields(List<IModPlugin> plugins) {
        var classes = new LinkedHashSet<Class<?>>();
        var packages = new HashSet<String>();
        for (var plugin : plugins) {
            if (isOther(plugin.getClass())) {
                packages.add(plugin.getClass().getPackageName() + ".");
                classes.add(plugin.getClass());
            }
        }
        var loader = ClearPluginFields.class.getClassLoader();
        for (var name : findNames(packages)) {
            try {
                // Not initialized, most of them are not needed here
                classes.add(Class.forName(name, false, loader));
            } catch (ClassNotFoundException | LinkageError | RuntimeException e) {
                // Needs another mod
                AllTheLeaks.LOGGER.debug("Could not load {}", name, e);
            }
        }
        var fields = new LinkedHashSet<Field>();
        var pluginClasses = plugins.stream().map(Object::getClass).collect(Collectors.toSet());
        for (var clazz : classes) {
            for (var field : findFields(clazz, true)) {
                // In the other classes it is not known whether the mod only sets its categories once
                if (pluginClasses.contains(clazz) || field.getType().getName().startsWith(JEI))
                    fields.add(field);
            }
        }
        return List.copyOf(fields);
    }

    private static Set<String> findNames(Set<String> packages) {
        var names = new LinkedHashSet<String>();
        for (var scanData : ModList.get().getAllScanData()) {
            for (var data : scanData.getClasses()) {
                var name = data.clazz().getClassName();
                if (name.toLowerCase(Locale.ROOT).contains("jei") && packages.stream().anyMatch(name::startsWith))
                    names.add(name);
            }
        }
        return names;
    }

    // Also the inherited ones. Final fields are only set once, so the mod could not work with the next JEI without them.
    // A final list is filled again
    private static List<Field> findFields(Class<?> clazz, boolean isStatic) {
        var fields = new ArrayList<Field>();
        for (var type = clazz; type != null && type != Object.class; type = type.getSuperclass()) {
            try {
                for (var field : type.getDeclaredFields()) {
                    var isList = Collection.class.isAssignableFrom(field.getType());
                    var canHold = isOther(type) ? isList || canHoldSession(field.getType())
                            : IRecipeCategory.class.isAssignableFrom(field.getType());
                    if (canHold && Modifier.isStatic(field.getModifiers()) == isStatic
                            && (isList || !Modifier.isFinal(field.getModifiers()))) {
                        field.setAccessible(true);
                        fields.add(field);
                    }
                }
            } catch (LinkageError | RuntimeException e) {
                AllTheLeaks.LOGGER.debug("Could not read the fields of {}", type, e);
            }
        }
        return fields;
    }
}
