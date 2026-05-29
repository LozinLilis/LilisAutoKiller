package org.lozin.lilisautokiller.events.pack.auto_task;

import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.Nullable;
import org.lozin.lilisautokiller.Main;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class AKTaskUtil {
	public static final Map<UUID, BukkitRunnable> tasks = new ConcurrentHashMap<>();
	
	public static void register (UUID u, BukkitRunnable r) {
		if ( tasks.containsKey(u) ) {
			tasks.get(u).cancel();
		}
		tasks.put(u, r);
	}
	
	public static void run (UUID u) {
		if ( tasks.containsKey(u) ) {
			tasks.get(u).runTask(Main.i);
		}
	}
	
	public static void runAsync (UUID u) {
		if ( tasks.containsKey(u) ) {
			tasks.get(u).runTaskAsynchronously(Main.i);
		}
	}
	
	public static void runLater (UUID u, long delay) {
		if ( tasks.containsKey(u) ) {
			tasks.get(u).runTaskLater(Main.i, delay);
		}
	}
	
	public static void runLaterAsync (UUID u, long delay) {
		if ( tasks.containsKey(u) ) {
			tasks.get(u).runTaskLaterAsynchronously(Main.i, delay);
		}
	}
	
	public static void runTimer (UUID u, long delay, long period) {
		if ( tasks.containsKey(u) ) {
			tasks.get(u).runTaskTimer(Main.i, delay, period);
		}
	}
	
	public static void runTimerAsync (UUID u, long delay, long period) {
		if ( tasks.containsKey(u) ) {
			tasks.get(u).runTaskTimerAsynchronously(Main.i, delay, period);
		}
	}
	
	public static void stop (UUID u, @Nullable Consumer<UUID> extraFunction) {
		if ( tasks.containsKey(u) ) {
			unregister(u);
			if ( extraFunction != null ) {
				extraFunction.accept(u);
			}
		}
	}
	
	public static void unregister (UUID u) {
		if ( tasks.containsKey(u) ) {
			tasks.get(u).cancel();
		}
		tasks.remove(u);
	}
	
	public static void stopLater (UUID u, double duration, @Nullable Consumer<UUID> extraFunction) {
		if ( tasks.containsKey(u) ) {
			BukkitTask t = new BukkitRunnable() {
				@Override
				public void run () {
					if ( tasks.containsKey(u) ) {
						if ( extraFunction != null ) {
							extraFunction.accept(u);
						}
						unregister(u);
					}
				}
			}.runTaskLater(Main.i, Long.parseLong(String.valueOf(Math.round(duration * 20))));
		}
	}
}
