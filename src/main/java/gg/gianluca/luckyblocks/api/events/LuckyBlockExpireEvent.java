package gg.gianluca.luckyblocks.api.events;

import gg.gianluca.luckyblocks.models.SpawnedLuckyBlock;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public class LuckyBlockExpireEvent extends Event {
    
    private static final HandlerList HANDLERS = new HandlerList();
    
    private final SpawnedLuckyBlock spawnedLuckyBlock;
    
    public LuckyBlockExpireEvent(SpawnedLuckyBlock spawnedLuckyBlock) {
        this.spawnedLuckyBlock = spawnedLuckyBlock;
    }
    
    public SpawnedLuckyBlock getSpawnedLuckyBlock() {
        return spawnedLuckyBlock;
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
