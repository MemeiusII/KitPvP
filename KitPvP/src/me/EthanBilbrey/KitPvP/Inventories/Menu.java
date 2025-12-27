package me.EthanBilbrey.KitPvP.Inventories;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public abstract class Menu
{
	
	protected Inventory inventory;
	
	public abstract Player getPlayer();
	
	public abstract String getMenuName();
	
	public abstract int getSlots();
	
	public abstract ItemStack[] setMenuItems();
	
	public void open() 
	{
		inventory = Bukkit.createInventory(getPlayer(), getSlots(), getMenuName());
		
		inventory.setContents(setMenuItems());
		
		getPlayer().openInventory(inventory);
	}
	
}

