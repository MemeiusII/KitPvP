package me.EthanBilbrey.KitPvP.Inventories;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.RegionContainer;



public class MenuClickEvent implements Listener
{
	@EventHandler
	public void onClick(InventoryClickEvent e) 
	{
		if(e.getView().getTitle().equals("Kits")) 
		{
			RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
			RegionManager regions = container.get(BukkitAdapter.adapt((e.getWhoClicked()).getWorld()));
			if(regions.hasRegion("kitpvpplugin")) 
			{
				//check if player is in region
				if(regions.getRegion("kitpvpplugin").contains(BlockVector3.at(e.getWhoClicked().getLocation().getX(),
						e.getWhoClicked().getLocation().getY(),
						e.getWhoClicked().getLocation().getZ()))) 
				{
					e.setCancelled(true);
					Player p = (Player) e.getWhoClicked();
					try 
					{
						ItemStack itemClicked = new ItemStack(e.getCurrentItem());
						ItemMeta itemMeta = itemClicked.getItemMeta();
						//Knight Kit
						if(itemMeta.getDisplayName().contains("Knight")) 
						{
							ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
							ItemMeta swordMeta = sword.getItemMeta();
							swordMeta.setDisplayName("Knight's sword");
							sword.setItemMeta(swordMeta);
							p.closeInventory();
							PlayerInventory playerInventory = p.getInventory();
							playerInventory.clear();
							playerInventory.setHelmet(new ItemStack(Material.IRON_HELMET));
							playerInventory.setChestplate(new ItemStack(Material.IRON_CHESTPLATE));
							playerInventory.setLeggings(new ItemStack(Material.IRON_LEGGINGS));
							playerInventory.setBoots(new ItemStack(Material.IRON_BOOTS));
							playerInventory.setItemInMainHand(sword);
							playerInventory.setItem(playerInventory.firstEmpty(), new ItemStack(Material.GOLDEN_APPLE));
							playerInventory.setItem(playerInventory.firstEmpty(), new ItemStack(Material.COOKED_BEEF, 64));
						}
						else if(itemMeta.getDisplayName().contains("Archer")) 
						{
							p.closeInventory();
							ItemStack bow = new ItemStack(Material.BOW);
							ItemMeta bowMeta = bow.getItemMeta();
							bowMeta.setDisplayName("Archer's bow");
							bow.setItemMeta(bowMeta);
							bow.addEnchantment(Enchantment.ARROW_INFINITE, 1);
							bow.addEnchantment(Enchantment.ARROW_DAMAGE, 2);
							PlayerInventory playerInventory = p.getInventory();
							playerInventory.clear();
							playerInventory.setHelmet(new ItemStack(Material.IRON_HELMET));
							playerInventory.setChestplate(new ItemStack(Material.IRON_CHESTPLATE));
							playerInventory.setLeggings(new ItemStack(Material.IRON_LEGGINGS));
							playerInventory.setBoots(new ItemStack(Material.IRON_BOOTS));
							playerInventory.setItemInMainHand(bow);
							playerInventory.setItem(playerInventory.firstEmpty(), new ItemStack(Material.GOLDEN_APPLE));
							playerInventory.setItem(playerInventory.firstEmpty(), new ItemStack(Material.ARROW));
							playerInventory.setItem(playerInventory.firstEmpty(), new ItemStack(Material.COOKED_BEEF, 64));
						}
					}catch(NullPointerException exc) {}
				}
			}
		}
	}
}
