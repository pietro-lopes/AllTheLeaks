package dev.uncandango.alltheleaks.mixin;

import com.google.common.base.Stopwatch;
import dev.uncandango.alltheleaks.AllTheLeaks;
import net.minecraft.client.multiplayer.ClientLevel;
//? if forge {
/*import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
*///?} else {
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
//?}
import org.jetbrains.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public interface UpdateableLevel<T> {
	List<WeakReference<UpdateableLevel<?>>> INSTANCES = new ArrayList<>();

	static <O extends UpdateableLevel<?>> void register(O object) {
		synchronized (INSTANCES) {
			INSTANCES.add(new WeakReference<>(object));
		}
	}

	static void clearNullReferences() {
		synchronized (INSTANCES) {
			INSTANCES.removeIf(reference -> reference.refersTo(null));
		}
	}

	void atl$onClientLevelUpdated(@Nullable ClientLevel level);

	class RenderEnginesUpdated extends Event {
		@Nullable ClientLevel level;

		public RenderEnginesUpdated(@Nullable ClientLevel level) {
			this.level = level;
		}


		public @Nullable ClientLevel getLevel() {
			return level;
		}
	}

	//? if <=1.20.1 {
	/*@Mod.EventBusSubscriber(Dist.CLIENT)
	*///?} else {
	@EventBusSubscriber(Dist.CLIENT)
	//?}
	class Manager {

		@SubscribeEvent
		static public void onLevelLoad(RenderEnginesUpdated event) {
			synchronized (INSTANCES) {
				var watch = Stopwatch.createStarted();
				// A copy, because updating an instance can create and register others
				for (var reference : List.copyOf(INSTANCES)) {
					var instance = reference.get();
					if (instance != null) {
						try {
							instance.atl$onClientLevelUpdated(event.getLevel());
						} catch (LinkageError ignored) {
							// The integrity check of its issue failed, the game goes on without the fix
						}
					}
				}
				clearNullReferences();
				((ArrayList<?>) INSTANCES).trimToSize();
				AllTheLeaks.LOGGER.debug("Updated {} level instances in {}ms", INSTANCES.size(), watch.stop().elapsed(TimeUnit.MILLISECONDS));
			}
		}
	}
}
