package gg.gianluca.luckyblocks.placeholders;

import gg.gianluca.luckyblocks.LuckyBlocksPlugin;
import gg.gianluca.luckyblocks.models.SpawnedLuckyBlock;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class LuckyBlocksExpansion extends PlaceholderExpansion {
    
    private final LuckyBlocksPlugin plugin;
    
    public LuckyBlocksExpansion(LuckyBlocksPlugin plugin) {
        this.plugin = plugin;
    }
    
    @Override
    @NotNull
    public String getIdentifier() {
        return "luckyblocks";
    }
    
    @Override
    @NotNull
    public String getAuthor() {
        return "Gianluca";
    }
    
    @Override
    @NotNull
    public String getVersion() {
        return plugin.getDescription().getVersion();
    }
    
    @Override
    public boolean persist() {
        return true;
    }
    
    @Override
    public String onPlaceholderRequest(Player player, @NotNull String params) {
        if (params.equalsIgnoreCase("countdown")) {
            // Find the player's active lucky block
            for (SpawnedLuckyBlock spawnedBlock : plugin.getLuckyBlockManager().getAllSpawnedLuckyBlocks()) {
                if (spawnedBlock.belongsTo(player)) {
                    return String.valueOf(spawnedBlock.getSecondsUntilDespawn());
                }
            }
            return "0";
        }
        
        if (params.equalsIgnoreCase("total")) {
            return String.valueOf(plugin.getLuckyBlockManager().getAllSpawnedLuckyBlocks().size());
        }
        
        return null;
    }
}
