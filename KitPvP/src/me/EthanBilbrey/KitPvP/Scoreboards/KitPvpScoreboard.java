package me.EthanBilbrey.KitPvP.Scoreboards;

import java.text.DecimalFormat;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;

import me.EthanBilbrey.KitPvP.Events.KitPvPLevelUpEvent;
import me.EthanBilbrey.KitPvP.FileHandling.PlayerStatsFileHandler;
import net.md_5.bungee.api.ChatColor;

public class KitPvpScoreboard 
{
	public Player player;
	
	public KitPvpScoreboard(Player player) 
	{
		this.player = player;
		update();
	}
	
	public void update() 
	{
		Scoreboard scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
		Objective obj = scoreboard.registerNewObjective(player.getDisplayName(), 
				"dummy", 
				ChatColor.YELLOW + "KitPvP");
		obj.setDisplaySlot(DisplaySlot.SIDEBAR);
		
		PlayerStatsFileHandler.reload();
		
		int kills = Integer.parseInt(PlayerStatsFileHandler.getValue("Players." + player.getUniqueId() + ".Kills"));
		int deaths = Integer.parseInt(PlayerStatsFileHandler.getValue("Players." + player.getUniqueId() + ".Deaths"));
		int level = Integer.parseInt(PlayerStatsFileHandler.getValue("Players." + player.getUniqueId() + ".Xp.Level"));
		int currentXp = Integer.parseInt(PlayerStatsFileHandler.getValue("Players." + player.getUniqueId() + ".Xp.Current"));
		int xpToNextLevel = Integer.parseInt(PlayerStatsFileHandler.getValue("Players." + player.getUniqueId() + ".Xp.XpToNextLevel"));
		double kd = 0.0;
		
		PlayerStatsFileHandler.setValue("Players." + player.getUniqueId() + ".Xp.Current", String.valueOf(currentXp));
		if(currentXp == xpToNextLevel || currentXp > xpToNextLevel) 
		{
			Bukkit.getPluginManager().callEvent(new KitPvPLevelUpEvent(player));
			level = Integer.parseInt(PlayerStatsFileHandler.getValue("Players." + player.getUniqueId() + ".Xp.Level"));
			currentXp = Integer.parseInt(PlayerStatsFileHandler.getValue("Players." + player.getUniqueId() + ".Xp.Current"));
			xpToNextLevel = Integer.parseInt(PlayerStatsFileHandler.getValue("Players." + player.getUniqueId() + ".Xp.XpToNextLevel"));
		}
		PlayerStatsFileHandler.save();
		
		DecimalFormat format = new DecimalFormat("#,###,###,##0.00");
		if(kills > 0 || deaths > 0) 
		{
			if(kills > deaths && (kills > 0 && deaths > 0)) 
			{
				kd = ((double) kills / (double) deaths);
			}
			else if(deaths > kills && (kills > 0 && deaths > 0)) 
			{
				kd = ((double) deaths / (double) kills) * -1;
			}
			else if(kills > 0 && deaths == 0) 
			{
				kd = (double) kills;
			}
			else if(kills == 0 && deaths > 0) 
			{
				kd = (double) (deaths * -1);
			}
			else if(kills > 0 && deaths > 0 && kills == deaths) 
			{
				kd = 1.0;
			}
		}
		else 
		{
			kd = 0.0;
		}
		
		Score twelve = obj.getScore("");
		Score eleven = obj.getScore(ChatColor.BOLD + "Your Stats:");
		Score ten = obj.getScore(ChatColor.BOLD + "" + ChatColor.YELLOW + "K/D: " + ChatColor.RESET + format.format(kd));
		Score nine = obj.getScore(ChatColor.BOLD + "" + ChatColor.YELLOW + "Kills: " + ChatColor.RESET + kills);
		Score eight = obj.getScore(ChatColor.BOLD + "" + ChatColor.YELLOW + "Deaths: " + ChatColor.RESET + deaths);
		Score seven = obj.getScore(ChatColor.BOLD + "" + ChatColor.YELLOW + "Level: " + ChatColor.RESET + level);
		Score six = obj.getScore(ChatColor.BOLD + "" + ChatColor.YELLOW + "Level Progress: " + ChatColor.RESET + currentXp + "/" + xpToNextLevel + "xp");
		Score five = obj.getScore(" ");
		Score four = obj.getScore(" ");
		Score three = obj.getScore(" ");
		Score two = obj.getScore(ChatColor.BOLD + "breezyCRFT.minehut.gg");
		Score one = obj.getScore(" ");
		
		twelve.setScore(12);
		eleven.setScore(11);
		ten.setScore(10);
		nine.setScore(9);
		eight.setScore(8);
		seven.setScore(7);
		six.setScore(6);
		five.setScore(5);
		four.setScore(4);
		three.setScore(3);
		two.setScore(2);
		one.setScore(1);
		
		player.setScoreboard(scoreboard);
	}
	
	public void hide() 
	{
		Scoreboard scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
		player.setScoreboard(scoreboard);
	}
}
