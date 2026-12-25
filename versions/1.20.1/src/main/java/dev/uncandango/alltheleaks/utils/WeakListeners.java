package dev.uncandango.alltheleaks.utils;

import net.jodah.typetools.TypeResolver;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Consumer;

/**
 * For objects that add themselves to an event bus and never leave it. One listener of each event stays on the bus and
 * calls the ones that still exist, so the object that a listener captures has to hold the listener itself.
 */
public final class WeakListeners {
    private static final Map<Class<?>, Set<Consumer<Event>>> LISTENERS = new HashMap<>();

    private WeakListeners() {
    }

    @SuppressWarnings("unchecked")
    public static void add(IEventBus bus, Consumer<?> listener) {
        // The same way the bus finds the event of a listener
        var type = (Class<Event>) TypeResolver.resolveRawArgument(Consumer.class, listener.getClass());
        synchronized (LISTENERS) {
            var listeners = LISTENERS.get(type);
            if (listeners == null) {
                listeners = Collections.newSetFromMap(new WeakHashMap<>());
                LISTENERS.put(type, listeners);
                bus.addListener(EventPriority.NORMAL, false, type, event -> call(type, event));
            }
            listeners.add((Consumer<Event>) listener);
        }
    }

    private static void call(Class<?> type, Event event) {
        List<Consumer<Event>> listeners;
        synchronized (LISTENERS) {
            listeners = List.copyOf(LISTENERS.get(type));
        }
        listeners.forEach(listener -> listener.accept(event));
    }
}
