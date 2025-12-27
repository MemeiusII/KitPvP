package me.EthanBilbrey.KitPvP;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.bukkit.WorldEditPlugin;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import com.sk89q.worldguard.protection.regions.RegionContainer;

import me.EthanBilbrey.KitPvP.Events.KitPvPLevelUpEvent;
import me.EthanBilbrey.KitPvP.FileHandling.PlayerStatsFileHandler;
import me.EthanBilbrey.KitPvP.FileHandling.SpawnPointFileHandler;
import me.EthanBilbrey.KitPvP.Inventories.MenuClickEvent;
import me.EthanBilbrey.KitPvP.Scoreboards.KitPvpScoreboard;
import me.EthanBilbrey.KitPvP.commands.KitCommand;
import me.EthanBilbrey.KitPvP.commands.RegionCommands;
import me.EthanBilbrey.KitPvP.commands.RegionsTabCompletion;
import net.md_5.bungee.api.ChatColor;


public class Main extends JavaPlugin implements Listener
{
	public static WorldGuardPlugin worldGuard;
	public static WorldEditPlugin worldEdit;
	
	@Override
	public void onEnable() 
	{
		SpawnPointFileHandler.setup();
		PlayerStatsFileHandler.setup();
		worldGuard = getWorldGuard();
		worldEdit = getWorldEdit();
		getServer().getPluginManager().registerEvents(this, this);
		getServer().getPluginManager().registerEvents(new MenuClickEvent(), this);
		this.getCommand("kitpvp").setExecutor(new RegionCommands());
		this.getCommand("kitpvp").setTabCompleter(new RegionsTabCompletion());
		this.getCommand("kit").setExecutor(new KitCommand());
	}
	
	public static WorldGuardPlugin getWorldGuard() 
	{
		Plugin p = Bukkit.getServer().getPluginManager().getPlugin("WorldGuard");
		if(p instanceof WorldGuardPlugin) 
		{
			return (WorldGuardPlugin) p;
		}
		else 
		{
			return null;
		}
	}
	
	public static WorldEditPlugin getWorldEdit() 
	{
		Plugin p = Bukkit.getServer().getPluginManager().getPlugin("WorldEdit");
		if(p instanceof WorldEditPlugin) 
		{
			return (WorldEditPlugin) p;
		}
		else 
		{
			return null;
		}
	}
	//If player is not in kitpvp region, clear their inventory
	@EventHandler
	public void onPlayerMove(PlayerMoveEvent e) 
	{
		RegionContainer rc = WorldGuard.getInstance().getPlatform().getRegionContainer();
		RegionManager rm = rc.get(BukkitAdapter.adapt(e.getPlayer().getWorld()));
		if(rm != null) 
		{
			try 
			{
				ProtectedRegion pr = rm.getRegion("kitpvpplugin");
				if(!pr.contains(BlockVector3.at(e.getPlayer().getLocation().getX(), 
						e.getPlayer().getLocation().getY(), 
						e.getPlayer().getLocation().getZ()))) 
				{
					PlayerInventory playerInventory = e.getPlayer().getInventory();
					for(ItemStack item : playerInventory) 
					{
						ItemMeta meta = item.getItemMeta();
						if(meta.getDisplayName().equals("Knight's sword") || meta.getDisplayName().equals("Archer's bow")) 
						{
							playerInventory.clear();
							break;
						}
					}
				}
			}catch(NullPointerException exc) {}
			
		}
	}
	public static Map<UUID, KitPvpScoreboard> scoreboards = new HashMap<UUID, KitPvpScoreboard>();
	//if player teleports, clear their inventory and open/close scoreboard
	//TODO: doesn't work with multiple players, uuid doesnt get printed, maybe list isnt being updated?
	@EventHandler
	public void onPlayerTeleport(PlayerTeleportEvent e) 
	{
		Player p = e.getPlayer();
		p.sendMessage("Event triggererd");
		PlayerInventory pInventory = p.getInventory();
		try 
		{
			for(ItemStack item : pInventory) 
			{
				ItemMeta meta = item.getItemMeta();
				if(meta.getDisplayName().equals("Knight's sword") || meta.getDisplayName().equals("Archer's bow")) 
				{
					pInventory.clear();
					break;
				}
		}
		}catch(NullPointerException exc) {}
		
		RegionContainer rc = WorldGuard.getInstance().getPlatform().getRegionContainer();
		RegionManager rm = rc.get(BukkitAdapter.adapt(e.getPlayer().getWorld()));
		if(rm != null) 
		{
			try 
			{
				Location to = e.getTo();
				ProtectedRegion pr = rm.getRegion("kitpvpplugin");
				if(pr.contains(BlockVector3.at(to.getX(), 
						to.getY(), 
						to.getZ()))) 
				{
					p.getInventory().clear();
					//check how many people are in list
					/*
					p.sendMessage(String.valueOf(scoreboards.size()));
					for(UUID id : scoreboards.keySet()) 
					{
						p.sendMessage(id.toString());
					}
					*/
					if(!scoreboards.containsKey(e.getPlayer().getUniqueId())) 
					{
						KitPvpScoreboard sb = new KitPvpScoreboard(p);
						UUID uuid = p.getUniqueId();
						scoreboards.put(uuid, sb);
						p.sendMessage("new scoreboard");
					}
					else if(scoreboards.containsKey(e.getPlayer().getUniqueId())) 
					{
						KitPvpScoreboard sb = scoreboards.get(p.getUniqueId());
						sb.update();
					}
					
					
				}
				else
				{
					if(scoreboards.containsKey(e.getPlayer().getUniqueId())) 
					{
						KitPvpScoreboard sb = scoreboards.get(p.getUniqueId());
						sb.hide();
						scoreboards.remove(p.getUniqueId());
						p.sendMessage("removed scoreboard");
					}
					p.sendMessage(String.valueOf(scoreboards.size()));
					for(UUID id : scoreboards.keySet()) 
					{
						p.sendMessage(id.toString());
					}
				}
			}catch(NullPointerException exc) {}
		}
	}
	
	//awards kill to killer and death to player who died, xp is gained here
	@EventHandler
	public void onPlayerDeath(PlayerDeathEvent e) 
	{
		RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
		RegionManager regions = container.get(BukkitAdapter.adapt(e.getEntity().getWorld()));
		if(regions != null && regions.hasRegion("kitpvpplugin")) 
		{
			Player p = e.getEntity();
			//check if player is in region
			if(regions.getRegion("kitpvpplugin").contains(BlockVector3.at(p.getLocation().getX(),
					p.getLocation().getY(),
					p.getLocation().getZ()))) 
			{
				
				if(p.getKiller() != null) 
				{
					//update deaths
					PlayerStatsFileHandler.reload();
					int playerDeaths = Integer.parseInt(PlayerStatsFileHandler.getValue("Players." + e.getEntity().getUniqueId() + ".Deaths"));
					playerDeaths++;
					PlayerStatsFileHandler.setValue("Players." + e.getEntity().getUniqueId() + ".Deaths", String.valueOf(playerDeaths));
					PlayerStatsFileHandler.save();
					//update scoreboard
					if(!scoreboards.containsKey(p.getUniqueId())) 
					{
						KitPvpScoreboard sb = new KitPvpScoreboard(p);
						UUID uuid = p.getUniqueId();
						scoreboards.put(uuid, sb);
					}
					else 
					{
						KitPvpScoreboard sb = scoreboards.get(p.getUniqueId());
						sb.update();
					}
					
					Player killer = e.getEntity().getKiller();
					
					//check if killer is in kitpvp region
					if(regions.getRegion("kitpvpplugin").contains(BlockVector3.at(killer.getLocation().getX(),
							killer.getLocation().getY(),
							killer.getLocation().getZ()))) 
					{
						PlayerStatsFileHandler.reload();
						int currentXp = Integer.parseInt(PlayerStatsFileHandler.getValue("Players." + killer.getUniqueId() + ".Xp.Current"));
						int xpToNextLevel = Integer.parseInt(PlayerStatsFileHandler.getValue("Players." + killer.getUniqueId() + ".Xp.XpToNextLevel"));
						currentXp += 10;
						PlayerStatsFileHandler.setValue("Players." + killer.getUniqueId() + ".Xp.Current", String.valueOf(currentXp));
						if(currentXp == xpToNextLevel || currentXp > xpToNextLevel) 
						{
							Bukkit.getPluginManager().callEvent(new KitPvPLevelUpEvent(killer));
						}
						int kills = Integer.parseInt(PlayerStatsFileHandler.getValue("Players." + killer.getUniqueId() + ".Kills"));
						kills++;
						PlayerStatsFileHandler.setValue("Players." + killer.getUniqueId() + ".Kills", String.valueOf(kills));
						PlayerStatsFileHandler.save();
						killer.getWorld().playSound(killer.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.0f);
						killer.sendMessage(ChatColor.GOLD + "+10xp");
						//update scoreboard
						if(!scoreboards.containsKey(killer.getUniqueId())) 
						{
							KitPvpScoreboard sb = new KitPvpScoreboard(killer);
							UUID uuid = killer.getUniqueId();
							scoreboards.put(uuid, sb);
						}
						else 
						{
							KitPvpScoreboard sb = scoreboards.get(killer.getUniqueId());
							sb.update();
						}
					}
				}
				
				//Handles player who died
				SpawnPointFileHandler.reload();
				if(SpawnPointFileHandler.getValue("SpawnPoint.X") != null &&
						SpawnPointFileHandler.getValue("SpawnPoint.Y") != null &&
						SpawnPointFileHandler.getValue("SpawnPoint.Z") != null) 
				{
					double x = Double.parseDouble(SpawnPointFileHandler.getValue("SpawnPoint.X"));
					double y = Double.parseDouble(SpawnPointFileHandler.getValue("SpawnPoint.Y"));
					double z = Double.parseDouble(SpawnPointFileHandler.getValue("SpawnPoint.Z"));
					e.getEntity().setBedSpawnLocation(new Location(e.getEntity().getWorld(), x, y, z), true);
					
					
					
					
				}
			}
		}
	}
	@EventHandler
	public void onPlayerJoin(PlayerJoinEvent e) 
	{
		PlayerStatsFileHandler.reload();
		if(!PlayerStatsFileHandler.getCustomFile().getConfigurationSection("Players").getKeys(false).contains(e.getPlayer().getUniqueId().toString())) 
		{
			PlayerStatsFileHandler.setValue("Players." + e.getPlayer().getUniqueId() + ".Kills", "0");
			PlayerStatsFileHandler.setValue("Players." + e.getPlayer().getUniqueId() + ".Deaths", "0");
			PlayerStatsFileHandler.setValue("Players." + e.getPlayer().getUniqueId() + ".Xp.Level", "0");
			PlayerStatsFileHandler.setValue("Players." + e.getPlayer().getUniqueId() + ".Xp.Current", "0");
			PlayerStatsFileHandler.setValue("Players." + e.getPlayer().getUniqueId() + ".Xp.XpToNextLevel", "10");
		}
		//always update player name in case of player changing their name
		PlayerStatsFileHandler.setValue("Players." + e.getPlayer().getUniqueId() + ".Name", e.getPlayer().getDisplayName());
		PlayerStatsFileHandler.save();
	}
	
	@EventHandler
	public void onPlayerQuit(PlayerQuitEvent e) 
	{
		if(scoreboards.containsKey(e.getPlayer().getUniqueId())) 
		{
			scoreboards.remove(e.getPlayer().getUniqueId());
		}
	}
	
	@EventHandler
	public void onPlayerLevelUp(KitPvPLevelUpEvent e) 
	{
		Player p = e.getPlayer();
		PlayerStatsFileHandler.reload();
		int level = Integer.parseInt(PlayerStatsFileHandler.getValue("Players." + p.getUniqueId() + ".Xp.Level"));
		int currentXp = Integer.parseInt(PlayerStatsFileHandler.getValue("Players." + p.getUniqueId() + ".Xp.Current"));
		int xpToNextLevel = Integer.parseInt(PlayerStatsFileHandler.getValue("Players." + p.getUniqueId() + ".Xp.XpToNextLevel"));
		level++;
		xpToNextLevel = (int) (xpToNextLevel * 2);
		PlayerStatsFileHandler.setValue("Players." + p.getUniqueId() + ".Xp.XpToNextLevel", String.valueOf(xpToNextLevel));
		PlayerStatsFileHandler.setValue("Players." + p.getUniqueId() + ".Xp.Level", String.valueOf(level));
		PlayerStatsFileHandler.save();
		p.sendMessage(ChatColor.GOLD + "" + ChatColor.ITALIC + "Level up!");
		p.getWorld().playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
		if(currentXp == xpToNextLevel || currentXp > xpToNextLevel) 
		{
			Bukkit.getPluginManager().callEvent(new KitPvPLevelUpEvent(p));
		}
	}
}
