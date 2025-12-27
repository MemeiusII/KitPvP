package me.EthanBilbrey.KitPvP.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.RegionContainer;

import me.EthanBilbrey.KitPvP.Inventories.MainKitMenu;
import net.md_5.bungee.api.ChatColor;

public class KitCommand implements CommandExecutor
{
	@Override
	public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) 
	{
		if(sender instanceof Player) 
		{
			if(cmd.getName().equals("kit")) 
			{
				RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
				RegionManager regions = container.get(BukkitAdapter.adapt(((Player) sender).getWorld()));
				if(regions.hasRegion("kitpvpplugin")) 
				{
					Player p = (Player) sender;
					//check if player is in region
					if(regions.getRegion("kitpvpplugin").contains(BlockVector3.at(p.getLocation().getX(),
							p.getLocation().getY(),
							p.getLocation().getZ()))) 
					{
						MainKitMenu menu = new MainKitMenu(p);
						menu.open();
					}
				}
				else 
				{
					((Player) sender).sendMessage(ChatColor.RED + "You must be in the KitPvP region!");
				}
			}
		}
		return true;
	}
}
