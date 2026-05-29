package org.lozin.lilisautokiller.command_utils.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.lozin.lilisautokiller.command_utils.commands.pack.C_Reload;
import org.lozin.lilisautokiller.command_utils.commands.pack.C_ToggleKiller;

public class COMMAND implements CommandExecutor {
	@Override
	public boolean onCommand (CommandSender s, Command c, String l, String[] a) {
		if ( C_Reload.run(s, a) ) return true;
		if ( C_ToggleKiller.run(s, a) ) return true;
		return false;
	}
}
