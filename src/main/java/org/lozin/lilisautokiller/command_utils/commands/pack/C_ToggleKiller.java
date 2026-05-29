package org.lozin.lilisautokiller.command_utils.commands.pack;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.lozin.lilisautokiller.enums.DF;
import org.lozin.lilisautokiller.events.pack.auto_task.AKTask;
import org.lozin.lilisautokiller.player.PD;
import org.lozin.lilislib.tool.string.Mesa;
import org.lozin.tool.yaml.Y;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class C_ToggleKiller {
	public static final Map<UUID, Boolean> PLAYER_TOGGLE = new ConcurrentHashMap<>();
	
	public static boolean run (CommandSender s, String[] a) {
		if ( can(a) ) {
			if ( ! (s instanceof Player) ) return false;
			Player p = (Player) s;
			boolean isEnabled = Y.getBoolean(DF.config.getPath(), "杀戮.启用");
			String prefix = Y.getString(DF.lang.getPath(), "prefix");
			if ( ! isEnabled ) {
				Mesa.send(s, prefix + Y.getString(DF.lang.getPath(), "warn.not_enabled"));
				return false;
			}
			AKTask ak = AKTask.get(p);
			if ( ! ak.checkCooldown() ) return false;
			PLAYER_TOGGLE.putIfAbsent(p.getUniqueId(), false);
			PLAYER_TOGGLE.put(p.getUniqueId(), ! PLAYER_TOGGLE.get(p.getUniqueId()));
			boolean on = PLAYER_TOGGLE.get(p.getUniqueId());
			String message = Y.getString(DF.lang.getPath(), "messages.toggle");
			if ( on ) {
				AKTask.get(p).init().register().runTimer().stopLater();
				Mesa.send(s, prefix + message + " &7(" + "&e开启" + "&7)");
				PD.get(p).updateAKTime();
				return true;
			}
			else {
				AKTask.get(p).unregister();
				Mesa.send(s, prefix + message + " &7(" + "&c关闭" + "&7)");
				PD.get(p).updateAKTime();
				return false;
			}
		}
		return false;
	}
	
	private static boolean can (String[] a) {
		return a.length == 1 && a[0].equalsIgnoreCase("toggle");
	}
}
