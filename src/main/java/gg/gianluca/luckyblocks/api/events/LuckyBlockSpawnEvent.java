package gg.gianluca.luckyblocks.api.events;

import gg.gianluca.luckyblocks.models.LuckyBlock;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public class LuckyBlockSpawnEvent extends Event implements Cancellable {
    
    private static final HandlerList HANDLERS = new HandlerList();
    private boolean cancelled = false;
    
    private final Player player;
    private final LuckyBlock luckyBlock;
    private final Location location;
    
    public LuckyBlockSpawnEvent(Player player, LuckyBlock luckyBlock, Location location) {
        this.player = player;
        this.luckyBlock = luckyBlock;
        this.location = location;
    }
    
    public Player getPlayer() {
        return player;
    }
    
    public LuckyBlock getLuckyBlock() {
        return luckyBlock;
    }
    
    public Location getLocation() {
        return location;
    }
    
    @Override
    public boolean isCancelled() {
        return cancelled;
    }
    
    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
