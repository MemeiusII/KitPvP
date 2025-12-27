package me.EthanBilbrey.KitPvP.commands;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

public class RegionsTabCompletion implements TabCompleter
{

	@Override
	public List<String> onTabComplete(CommandSender sender, Command cmd, String label, String[] args) 
	{
		if(args.length == 1) 
		{
			List<String> options = new ArrayList<String>();
			options.add("createregion");
			options.add("removeregion");
			options.add("setspawnpoint");
			options.add("removespawnpoint");
			options.add("stats");
			return options;
		}
		return null;
	}

}
