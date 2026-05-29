package org.lozin.lilisautokiller.command_utils.commands.pack;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.lozin.lilisautokiller.Main;
import org.lozin.lilisautokiller.enums.DF;
import org.lozin.lilisautokiller.events.pack.auto_task.AKTask;
import org.lozin.lilisautokiller.events.pack.particle.Beam;
import org.lozin.lilislib.tool.string.Mesa;
import org.lozin.lilislib.tool.yaml.YamlFactory;
import org.lozin.tool.yaml.Y;

public class C_Reload {
	
	public static boolean run (CommandSender s, String[] a) {
		if ( can(a) ) {
			long now = System.currentTimeMillis();
			YamlFactory.clearCache(Main.i, null);
			DF.saveAll();
			for ( Player p : Bukkit.getOnlinePlayers() ) {
				AKTask.get(p).unregister();
				if ( ! C_ToggleKiller.PLAYER_TOGGLE.isEmpty() ) {
					if ( C_ToggleKiller.PLAYER_TOGGLE.containsKey(p.getUniqueId()) && C_ToggleKiller.PLAYER_TOGGLE.get(p.getUniqueId()) ) {
						C_ToggleKiller.PLAYER_TOGGLE.remove(p.getUniqueId());
						Mesa.send(p, Y.getString(DF.lang.getPath(), "prefix") + Y.getString(DF.lang.getPath(), "messages.toggle") + " &7(&c关闭&7)");
					}
				}
			}
			Main.i.reloadConfig();
			AKTask.initMembers();
			Beam.init();
			String prefix = Y.getString(DF.lang.getPath(), "prefix");
			String message = Y.getString(DF.lang.getPath(), "messages.reload");
			Mesa.send(s, prefix + message + " &7(&8" + (System.currentTimeMillis() - now) + "ms&7)");
			return true;
		}
		return false;
	}
	
	private static boolean can (String[] a) {
		return a.length == 1 && a[0].equals("reload");
	}
}
