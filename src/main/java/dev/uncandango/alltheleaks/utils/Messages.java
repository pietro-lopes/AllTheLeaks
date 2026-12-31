package dev.uncandango.alltheleaks.utils;

import com.google.gson.JsonParser;
import dev.uncandango.alltheleaks.AllTheLeaks;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * The texts of en_us.json. They are sent with the English one, which players see when their game does not have the mod
 * or their language.
 */
public final class Messages {
    private static final String PREFIX = "alltheleaks.message.";
    private static final Map<String, String> ENGLISH = load();

    private Messages() {
    }

    /** @param args components keep their style and links, anything else is sent as text */
    public static MutableComponent of(String key, Object... args) {
        var sent = Arrays.stream(args).map(arg -> arg instanceof Component ? arg : String.valueOf(arg)).toArray();
        return Component.translatableWithFallback(PREFIX + key, ENGLISH.get(PREFIX + key), sent);
    }

    public static boolean exists(String key) {
        return ENGLISH.containsKey(PREFIX + key);
    }

    /** For the log, which is in English in every language of the game */
    public static String english(Component message) {
        if (!(message.getContents() instanceof TranslatableContents contents) || contents.getFallback() == null)
            return message.getString();
        return String.format(contents.getFallback(), Arrays.stream(contents.getArgs())
                .map(arg -> arg instanceof Component component ? english(component) : arg).toArray());
    }

    private static Map<String, String> load() {
        var texts = new HashMap<String, String>();
        try (var in = Messages.class.getResourceAsStream("/assets/" + AllTheLeaks.MOD_ID + "/lang/en_us.json")) {
            JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject().entrySet()
                    .forEach(entry -> texts.put(entry.getKey(), entry.getValue().getAsString()));
        } catch (Exception e) {
            // Without it the messages are only their keys, the game must still start
            AllTheLeaks.LOGGER.error("Failed to read the messages", e);
        }
        return texts;
    }
}
