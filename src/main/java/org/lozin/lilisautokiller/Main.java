package org.lozin.lilisautokiller;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.lozin.lilisautokiller.command_utils.commands.COMMAND;
import org.lozin.lilisautokiller.command_utils.tabs.TAB;
import org.lozin.lilisautokiller.enums.DF;
import org.lozin.lilisautokiller.events.EVENT;
import org.lozin.lilisautokiller.events.pack.auto_task.AKTask;
import org.lozin.lilisautokiller.events.pack.particle.Beam;
import org.lozin.lilislib.tool.string.Logger;

public final class Main extends JavaPlugin {
	
	public static Main i;
	
	@Override
	public void onEnable () {
		long start = System.currentTimeMillis();
		i = this;
		init();
		DF.saveAll();
		AKTask.initMembers();
		Beam.init();
		sendEnabledMessage(start);
	}
	
	private static void init () {
		i.getCommand("lilis_killer").setExecutor(new COMMAND());
		i.getCommand("lilis_killer").setTabCompleter(new TAB());
		Bukkit.getPluginManager().registerEvents(new EVENT(), i);
	}
	
	private void sendEnabledMessage (long start) {
		Logger.log(this, " ");
		Logger.log(this, "&7========== &eLilis&cAK&7 ==========");
		Logger.log(this, " ");
		Logger.log(this, "&7版本: &e" + getDescription().getVersion());
		Logger.log(this, "&7作者: &e" + String.join(getDescription().getAuthors().toString(), ", "));
		Logger.log(this, "&7QQ: &93531557655");
		Logger.log(this, " ");
		Logger.log(this, "&7========== &eLilis&cAK&7 ==========");
		Logger.log(this, " ");
		Logger.log(this, "&7已初始化并启用插件, 耗时: &e" + (System.currentTimeMillis() - start) + "ms");
		Logger.log(this, " ");
		Logger.log(this, "&e欢迎使用 LilisAutoKiller, 感谢您的支持!");
		Logger.log(this, " ");
	}
	
	@Override
	public void onDisable () {
		for ( Player p : Bukkit.getOnlinePlayers() ) {
			AKTask.get(p).unregister();
		}
	}
}
