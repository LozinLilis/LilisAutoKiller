package org.lozin.lilisautokiller.player;

import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PD {
	
	private static final Map<UUID, PD> PLAYER_DATA = new ConcurrentHashMap<>();
	public final Player player;
	public long lastAKTime;
	
	public PD (Player player) {
		this.player = player;
	}
	
	public static PD get (Player p) {
		if ( PLAYER_DATA.containsKey(p.getUniqueId()) ) return PLAYER_DATA.get(p.getUniqueId());
		PD pd = new PD(p);
		PLAYER_DATA.put(p.getUniqueId(), pd);
		return PLAYER_DATA.get(p.getUniqueId());
	}
	
	public static void unregister (Player p) {
		PLAYER_DATA.remove(p.getUniqueId());
	}
	
	public void updateAKTime () {
		lastAKTime = System.currentTimeMillis();
	}
}
