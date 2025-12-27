package me.EthanBilbrey.KitPvP.Inventories;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import net.md_5.bungee.api.ChatColor;

public class MainKitMenu extends Menu
{
	
	public Player player;
	
	public MainKitMenu(Player player) 
	{
		this.player = player;
	}

	@Override
	public Player getPlayer() {
		return player;
	}

	@Override
	public String getMenuName() {
		return "Kits";
	}

	@Override
	public int getSlots() {
		return 27;
	}

	@Override
	public ItemStack[] setMenuItems() {
		ItemStack space = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
		//Knight kit icon
		ItemStack diamondSword = new ItemStack(Material.DIAMOND_SWORD);
		ItemMeta swordMeta = diamondSword.getItemMeta();
		swordMeta.setDisplayName(ChatColor.BOLD + "Knight");
		List<String> swordLore = new ArrayList<String>();
		swordLore.add("Sword with armor and a golden apple");
		swordMeta.setLore(swordLore);
		diamondSword.setItemMeta(swordMeta);
		//Archer kit icon
		ItemStack bow = new ItemStack(Material.BOW);
		ItemMeta bowMeta = bow.getItemMeta();
		bowMeta.setDisplayName(ChatColor.BOLD + "Archer");
		List<String> bowLore = new ArrayList<String>();
		bowLore.add("Punch II, Infinity I bow with armor and a golden apple");
		bowMeta.setLore(bowLore);
		bow.setItemMeta(bowMeta);
		
		//Menu contents
		ItemStack[] menuContents = {space, space, space, space, space, space, space, space, space,
									space, space, space, diamondSword, space, bow, space, space, space,
									space, space, space, space, space, space, space, space, space};
		return menuContents;
	}

}
