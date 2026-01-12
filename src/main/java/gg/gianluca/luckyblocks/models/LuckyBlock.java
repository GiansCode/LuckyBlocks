package gg.gianluca.luckyblocks.models;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;

public class LuckyBlock {
    
    private final String id;
    private final Material blockType;
    private final double spawnChance;
    private final ConfigurationSection requirements;
    private final List<String> spawnActions;
    private final List<String> breakActions;
    private final List<String> hologramLines;
    private final int despawnTime;
    private final String despawnMessage;
    
    public LuckyBlock(String id, ConfigurationSection config) {
        this.id = id;
        this.blockType = Material.valueOf(config.getString("block-type", "GOLD_BLOCK").toUpperCase());
        this.spawnChance = config.getDouble("spawn-chance", 100.0);
        this.requirements = config.getConfigurationSection("requirements");
        this.spawnActions = config.getStringList("spawn-actions");
        this.breakActions = config.getStringList("break-actions");
        this.hologramLines = config.getStringList("hologram");
        this.despawnTime = config.getInt("despawn-time", 300);
        this.despawnMessage = config.getString("despawn-message", "");
    }
    
    public String getId() {
        return id;
    }
    
    public Material getBlockType() {
        return blockType;
    }
    
    public double getSpawnChance() {
        return spawnChance;
    }
    
    public ConfigurationSection getRequirements() {
        return requirements;
    }
    
    public List<String> getSpawnActions() {
        return new ArrayList<>(spawnActions);
    }
    
    public List<String> getBreakActions() {
        return new ArrayList<>(breakActions);
    }
    
    public List<String> getHologramLines() {
        return new ArrayList<>(hologramLines);
    }
    
    public int getDespawnTime() {
        return despawnTime;
    }
    
    public String getDespawnMessage() {
        return despawnMessage;
    }
}
