package me.EthanBilbrey.KitPvP.FileHandling;

import java.io.File;
import java.io.IOException;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

public class PlayerStatsFileHandler 
{
	private static File file;
	private static FileConfiguration customFile;
	
	public static void setup() 
	{
		try 
		{
			file = new File(Bukkit.getServer().getPluginManager().getPlugin("KitPvP").getDataFolder(), "KitPvPPlayerStats.yml");
			
			if(!file.exists()) 
			{
				customFile = YamlConfiguration.loadConfiguration(file);
				file.getParentFile().mkdirs();
				
				file.createNewFile();
				customFile.createSection("Players");
				customFile.save(file);
			}
		}
		catch(IOException e) 
		{
			e.printStackTrace();
		}
		
	}
	
	public static void save() 
	{
		try 
		{
			customFile.save(file);
		}
		catch(IOException e) 
		{
			e.printStackTrace();
		}
	}
	//call before using file
	public static void reload() 
	{
		customFile = YamlConfiguration.loadConfiguration(file);
	}
	
	public static void setValue(String path, String value) 
	{
		customFile.set(path, value);
	}
	
	public static String getValue(String path) 
	{
		String value = String.valueOf(customFile.get(path));
		return value;
	}
	
	public static YamlConfiguration getCustomFile() 
	{
		return (YamlConfiguration) customFile;
	}
}
