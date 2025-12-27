package me.EthanBilbrey.KitPvP.Events;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class KitPvPLevelUpEvent extends Event
{

	private Player player;
	
	public KitPvPLevelUpEvent(Player player) 
	{
		this.player = player;
	}
	
	public Player getPlayer() 
	{
		return player;
	}
	
	private static final HandlerList handlers = new HandlerList();
	
	public HandlerList getHandlers() {
        return handlers;
    }
	
	public static HandlerList getHandlerList() {
		return handlers;
	}

}
