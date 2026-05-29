package org.lozin.lilisautokiller.command_utils.tabs;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.lozin.lilisautokiller.command_utils.tabs.pack.T_Top;

import java.util.Collections;
import java.util.List;

public class TAB implements org.bukkit.command.TabCompleter {
	@Override
	public List<String> onTabComplete (CommandSender s, Command c, String l, String[] a) {
		if ( T_Top.can(a) ) return T_Top.get(a);
		return Collections.emptyList();
	}
}
