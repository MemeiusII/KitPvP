package me.EthanBilbrey.KitPvP.commands;

import java.text.DecimalFormat;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.sk89q.worldedit.IncompleteRegionException;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.Region;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedCuboidRegion;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import com.sk89q.worldguard.protection.regions.RegionContainer;

import me.EthanBilbrey.KitPvP.Main;
import me.EthanBilbrey.KitPvP.FileHandling.PlayerStatsFileHandler;
import me.EthanBilbrey.KitPvP.FileHandling.SpawnPointFileHandler;
import net.md_5.bungee.api.ChatColor;

public class RegionCommands implements CommandExecutor 
{
	@Override
	public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
		if(sender instanceof Player && ((Player) sender).isOp()) 
		{
			if(cmd.getName().equalsIgnoreCase("kitpvp")) 
			{
				if(args[0].equalsIgnoreCase("createregion")) 
				{
					try 
					{
						Region r = Main.worldEdit.getSession((Player) sender).getSelection();
						if(r == null) 
						{
							((Player) sender).sendMessage(ChatColor.RED + "Selection is null");
						}
						else 
						{
							RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
							RegionManager regions = container.get(BukkitAdapter.adapt(((Player)sender).getWorld()));
							if(regions.hasRegion("kitpvpplugin")) 
							{
								((Player) sender).sendMessage(ChatColor.RED + "Kit pvp region already exists");
							}
							else 
							{
								ProtectedRegion pr = new ProtectedCuboidRegion("kitpvpplugin", r.getMaximumPoint(), r.getMinimumPoint());
								regions.addRegion(pr);
								((Player) sender).sendMessage(ChatColor.GREEN + "Region successfully created!");
							}
						}
					} catch (IncompleteRegionException e) {
						((Player) sender).sendMessage(ChatColor.RED + "Region has not been selected!");
					}
				}
				else if(args[0].equalsIgnoreCase("removeregion")) 
				{
					RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
					RegionManager regions = container.get(BukkitAdapter.adapt(((Player) sender).getWorld()));
					if(regions != null && regions.hasRegion("kitpvpplugin")) 
					{
						regions.removeRegion("kitpvpplugin");
						((Player) sender).sendMessage(ChatColor.GREEN + "Kit pvp region removed!");
					}
					else 
					{
						((Player) sender).sendMessage(ChatColor.RED + "Kit pvp region has not been set");
					}
				}
				else if(args[0].equalsIgnoreCase("setspawnpoint") && ((Player) sender).isOp()) 
				{
					RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
					RegionManager regions = container.get(BukkitAdapter.adapt(((Player) sender).getWorld()));
					if(regions != null && regions.hasRegion("kitpvpplugin")) 
					{
						Player p = (Player) sender;
						//check if player is in region
						if(regions.getRegion("kitpvpplugin").contains(BlockVector3.at(p.getLocation().getX(),
								p.getLocation().getY(),
								p.getLocation().getZ()))) 
						{
							SpawnPointFileHandler.reload();
							if(SpawnPointFileHandler.getValue("SpawnPoint.X") == null &&
									SpawnPointFileHandler.getValue("SpawnPoint.Y") == null &&
									SpawnPointFileHandler.getValue("SpawnPoint.Z") == null) 
							{
								SpawnPointFileHandler.setValue("SpawnPoint.X", String.valueOf(p.getLocation().getX()));
								SpawnPointFileHandler.setValue("SpawnPoint.Y", String.valueOf(p.getLocation().getY()));
								SpawnPointFileHandler.setValue("SpawnPoint.Z", String.valueOf(p.getLocation().getZ()));
								SpawnPointFileHandler.save();
								p.sendMessage(ChatColor.GREEN + "Spawnpoint saved!");
							}
							else 
							{
								SpawnPointFileHandler.setValue("SpawnPoint.X", String.valueOf(p.getLocation().getX()));
								SpawnPointFileHandler.setValue("SpawnPoint.Y", String.valueOf(p.getLocation().getY()));
								SpawnPointFileHandler.setValue("SpawnPoint.Z", String.valueOf(p.getLocation().getZ()));
								SpawnPointFileHandler.save();
								p.sendMessage(ChatColor.GREEN + "Spawnpoint changed!");
							}
							
						}
						else 
						{
							p.sendMessage(ChatColor.RED + "Spawnpoint must be in kit pvp region!");
						}
					}
					else 
					{
						((Player) sender).sendMessage(ChatColor.RED + "Kit pvp region has not been set!");
					}
				}
				else if(args[0].equalsIgnoreCase("removespawnpoint") && ((Player) sender).isOp()) 
				{
					RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
					RegionManager regions = container.get(BukkitAdapter.adapt(((Player) sender).getWorld()));
					if(regions != null && regions.hasRegion("kitpvpplugin")) 
					{
						Player p = (Player) sender;
						//check if player is in region
						SpawnPointFileHandler.reload();
						if(SpawnPointFileHandler.getValue("SpawnPoint.X") != null &&
								SpawnPointFileHandler.getValue("SpawnPoint.Y") != null &&
								SpawnPointFileHandler.getValue("SpawnPoint.Z") != null) 
						{
							//Set to null
							SpawnPointFileHandler.setValue("SpawnPoint.X", null);
							SpawnPointFileHandler.setValue("SpawnPoint.Y", null);
							SpawnPointFileHandler.setValue("SpawnPoint.Z", null);
							SpawnPointFileHandler.save();
							p.sendMessage(ChatColor.GREEN + "Spawnpoint removed!");
						}
						else 
						{
							p.sendMessage(ChatColor.GREEN + "No spawnpoint set!");
						}
							
						}
					}
				else if(args[0].equals("stats")) 
				{
					Player p = (Player) sender;
					PlayerStatsFileHandler.reload();
					
					int kills = Integer.parseInt(PlayerStatsFileHandler.getValue("Players." + p.getUniqueId() + ".Kills"));
					int deaths = Integer.parseInt(PlayerStatsFileHandler.getValue("Players." + p.getUniqueId() + ".Deaths"));
					int level = Integer.parseInt(PlayerStatsFileHandler.getValue("Players." + p.getUniqueId() + ".Xp.Level"));
					p.sendMessage(ChatColor.BOLD +"Your Stats:");
					p.sendMessage(ChatColor.BOLD + "" + ChatColor.YELLOW + "Level: "+ ChatColor.RESET + level);
					if(kills > 0 || deaths > 0) 
					{
						DecimalFormat format = new DecimalFormat("#,###,###,##0.00");
						if(kills > deaths && (kills > 0 && deaths > 0)) 
						{
							double kd = ((double) kills / (double) deaths);
							p.sendMessage(ChatColor.BOLD + "" + ChatColor.YELLOW + "K/D: "+ ChatColor.RESET + format.format(kd));
						}
						else if(deaths > kills && (kills > 0 && deaths > 0)) 
						{
							double kd = ((double) deaths / (double) kills);
							p.sendMessage(ChatColor.BOLD + "" + ChatColor.YELLOW + "K/D: "+ ChatColor.RESET + "-" + format.format(kd));
						}
						else if(kills > 0 && deaths == 0) 
						{
							p.sendMessage(ChatColor.BOLD + "" + ChatColor.YELLOW + "K/D: "+ ChatColor.RESET + kills + ".0");
						}
						else if(kills == 0 && deaths > 0) 
						{
							p.sendMessage(ChatColor.BOLD + "" + ChatColor.YELLOW + "K/D: "+ ChatColor.RESET + "-" + deaths + ".0");
						}
					}
					else 
					{
						p.sendMessage(ChatColor.BOLD + "" + ChatColor.YELLOW + "K/D: "+ ChatColor.RESET + "0.0");
					}
					
					p.sendMessage(ChatColor.BOLD + "" + ChatColor.YELLOW + "Kills: "+ ChatColor.RESET + kills);
					p.sendMessage(ChatColor.BOLD + "" + ChatColor.YELLOW + "Deaths: "+ ChatColor.RESET + deaths);
				}
					
				}
			}
		return true;
	}
}
