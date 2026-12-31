package dev.uncandango.alltheleaks.mixin;

import com.google.common.base.Stopwatch;
import com.google.common.collect.HashMultimap;
import dev.uncandango.alltheleaks.AllTheLeaks;
import net.minecraft.client.player.LocalPlayer;
//? if forge {
/*import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
*///?} else {
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

//?}

import java.lang.ref.WeakReference;
import java.util.concurrent.TimeUnit;

public interface UpdateablePlayer<T> {
	HashMultimap<Class<?>, WeakReference<UpdateablePlayer<?>>> INSTANCES = HashMultimap.create();

	static <O extends UpdateablePlayer<?>> void register(O object) {
		synchronized (INSTANCES) {
			INSTANCES.put(object.getClass(), new WeakReference<>(object));
		}
	}

	void atl$onClientPlayerUpdated(LocalPlayer player);

	//? if <=1.20.1 {
	/*@Mod.EventBusSubscriber(Dist.CLIENT)
	*///?} else {
	@EventBusSubscriber(Dist.CLIENT)
	//?}
	class Manager {

		@SubscribeEvent
		//? if <=1.20.1 {
		/*static public void onClientClone(ClientPlayerNetworkEvent.Clone event) {
		*///?} else {
		public static void onClientClone(ClientPlayerNetworkEvent.Clone event) {
		//?}
			synchronized (INSTANCES) {
				var it = INSTANCES.values().iterator();
				var watch = Stopwatch.createStarted();
				int count = 0;
				while (it.hasNext()) {
					count++;
					var instance = it.next().get();
					if (instance != null) {
						try {
							instance.atl$onClientPlayerUpdated(event.getNewPlayer());
						} catch (LinkageError ignored) {
							// The integrity check of its issue failed, the game goes on without the fix
						}
					} else {
						it.remove();
					}
				}
				AllTheLeaks.LOGGER.debug("Updated {} player instances in {}ms", count, watch.stop().elapsed(TimeUnit.MILLISECONDS));
			}
		}
	}
}
