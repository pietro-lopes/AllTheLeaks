package dev.uncandango.alltheleaks.utils;

import java.lang.ref.WeakReference;

/** Doesn't keep its value alive, for values that something else holds for as long as they are needed */
public class WeakThreadLocal<T> extends ThreadLocal<T> {
    private final ThreadLocal<WeakReference<T>> reference = new ThreadLocal<>();

    @Override
    public T get() {
        var current = reference.get();
        return current == null ? null : current.get();
    }

    @Override
    public void set(T value) {
        var current = reference.get();
        // Mostly set to the same value again
        if (current == null || !current.refersTo(value))
            reference.set(new WeakReference<>(value));
    }

    @Override
    public void remove() {
        reference.remove();
    }
}
