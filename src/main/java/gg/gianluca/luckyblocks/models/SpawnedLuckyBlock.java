package gg.gianluca.luckyblocks.models;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SpawnedLuckyBlock {
    
    private final UUID playerId;
    private final LuckyBlock luckyBlock;
    private final Location location;
    private final long spawnTime;
    private List<TextDisplay> displayEntities;
    
    public SpawnedLuckyBlock(UUID playerId, LuckyBlock luckyBlock, Location location) {
        this.playerId = playerId;
        this.luckyBlock = luckyBlock;
        this.location = location;
        this.spawnTime = System.currentTimeMillis();
    }
    
    public UUID getPlayerId() {
        return playerId;
    }
    
    public LuckyBlock getLuckyBlock() {
        return luckyBlock;
    }
    
    public Location getLocation() {
        return location;
    }
    
    public long getSpawnTime() {
        return spawnTime;
    }
    
    public int getSecondsUntilDespawn() {
        long elapsed = (System.currentTimeMillis() - spawnTime) / 1000;
        int remaining = luckyBlock.getDespawnTime() - (int) elapsed;
        return Math.max(0, remaining);
    }
    
    public boolean hasExpired() {
        return getSecondsUntilDespawn() <= 0;
    }
    
    public List<TextDisplay> getDisplayEntities() {
        return displayEntities;
    }
    
    public void setDisplayEntities(List<TextDisplay> displayEntities) {
        this.displayEntities = displayEntities;
    }
    
    public boolean belongsTo(Player player) {
        return playerId.equals(player.getUniqueId());
    }
}
