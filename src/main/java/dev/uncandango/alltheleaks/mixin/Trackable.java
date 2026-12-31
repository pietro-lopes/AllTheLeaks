package dev.uncandango.alltheleaks.mixin;

import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.objects.ObjectOpenCustomHashSet;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

public interface Trackable {
	IdentityHashMap<Class<?>, ObjectOpenCustomHashSet<TrackedReference>> TRACKABLE_MAP = new IdentityHashMap<>();
	Hash.Strategy<TrackedReference> WEAK_REFERENCE_STRATEGY = new Hash.Strategy<>() {
		@Override
		public int hashCode(TrackedReference o) {
			return o.hash;
		}

		@Override
		public boolean equals(TrackedReference o, TrackedReference k1) {
			// The hash first, so get() is only called when it is most likely the same object
			return o == k1 || o != null && k1 != null && o.hash == k1.hash && k1.refersTo(o.get());
		}
	};
	ReentrantLock LOCK = new ReentrantLock();

	default TrackedReference wrap(){
		return new TrackedReference(this);
	}

	default void startTracking(){
		LOCK.lock();
		TRACKABLE_MAP.computeIfAbsent(atl$getBaseClass(), (key) -> Trackable.createWeakRefBasedSet()).add(wrap());
		LOCK.unlock();
	}

	// HeapLeaks finds this set by its class name, Trackable$2, so it has to stay the second anonymous class
	static ObjectOpenCustomHashSet<TrackedReference> createWeakRefBasedSet(){
		return new ObjectOpenCustomHashSet<>(WEAK_REFERENCE_STRATEGY) {
			@Override
			public boolean trim() {
				this.removeIf(reference -> reference.refersTo(null));
				return super.trim();
			}
		};
	}

	static void clearNullReferences(){
		LOCK.lock();
		Trackable.TRACKABLE_MAP.values().forEach(ObjectOpenCustomHashSet::trim);
		LOCK.unlock();
	}

	static void startTracking(Object o){
		if (o instanceof Trackable trackable) {
			trackable.startTracking();
		}
	}

	static Map<Class<?>, Map<Class<?>, Long>> getSummary(){
		Map<Class<?>, Map<Class<?>, Long>> resultMap = new HashMap<>();
		LOCK.lock();
		Trackable.TRACKABLE_MAP.forEach((key, value) -> {
			Map<Class<?>, Long> innerMap = value.stream()
				.filter(reference -> !reference.refersTo(null))
				.collect(Collectors.groupingBy(reference -> reference.type, Collectors.counting()));
			resultMap.put(key, innerMap);
		});
		LOCK.unlock();
		return resultMap;
	}

	/** Nested classes with the outer one, "Holder" alone says nothing. JEI has a RecipeManager too */
	static String nameOf(Class<?> type){
		var name = type.getName();
		return (name.startsWith("mezz.jei.") && !name.endsWith(".JeiRuntime") ? "JEI " : "")
			+ name.substring(name.lastIndexOf('.') + 1).replace('$', '.');
	}

	Class<?> atl$getBaseClass();

	/**
	 * Keeps the hash and the class of the object, so they can be read without get(). Calling get() while the garbage
	 * collector is marking keeps the object alive until the next collection, and it would look leaked.
	 */
	final class TrackedReference extends WeakReference<Trackable> {
		private final int hash;
		private final Class<?> type;

		private TrackedReference(Trackable object) {
			super(object);
			this.hash = System.identityHashCode(object);
			this.type = object.getClass();
		}
	}
}
