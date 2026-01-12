package gg.gianluca.luckyblocks.api.events;

import gg.gianluca.luckyblocks.models.LuckyBlock;
import gg.gianluca.luckyblocks.models.SpawnedLuckyBlock;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public class LuckyBlockBreakEvent extends Event implements Cancellable {
    
    private static final HandlerList HANDLERS = new HandlerList();
    private boolean cancelled = false;
    
    private final Player player;
    private final SpawnedLuckyBlock spawnedLuckyBlock;
    
    public LuckyBlockBreakEvent(Player player, SpawnedLuckyBlock spawnedLuckyBlock) {
        this.player = player;
        this.spawnedLuckyBlock = spawnedLuckyBlock;
    }
    
    public Player getPlayer() {
        return player;
    }
    
    public SpawnedLuckyBlock getSpawnedLuckyBlock() {
        return spawnedLuckyBlock;
    }
    
    public LuckyBlock getLuckyBlock() {
        return spawnedLuckyBlock.getLuckyBlock();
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
