package gg.gianluca.luckyblocks.api;

import gg.gianluca.luckyblocks.LuckyBlocksPlugin;
import gg.gianluca.luckyblocks.models.LuckyBlock;
import gg.gianluca.luckyblocks.models.SpawnedLuckyBlock;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.Optional;

public class LuckyBlocksAPI {
    
    private static LuckyBlocksPlugin plugin;
    
    public static void setPlugin(LuckyBlocksPlugin instance) {
        plugin = instance;
    }
    
    public static LuckyBlocksPlugin getPlugin() {
        return plugin;
    }
    
    public static Optional<LuckyBlock> getLuckyBlock(String id) {
        return Optional.ofNullable(plugin.getLuckyBlockManager().getLuckyBlock(id));
    }
    
    public static Collection<LuckyBlock> getAllLuckyBlocks() {
        return plugin.getLuckyBlockManager().getAllLuckyBlocks();
    }
    
    public static void spawnLuckyBlock(Player player, LuckyBlock luckyBlock, Location location) {
        plugin.getLuckyBlockManager().spawnLuckyBlock(player, luckyBlock, location);
    }
    
    public static Optional<SpawnedLuckyBlock> getSpawnedLuckyBlock(Location location) {
        return plugin.getLuckyBlockManager().getSpawnedLuckyBlock(location);
    }
    
    public static Collection<SpawnedLuckyBlock> getAllSpawnedLuckyBlocks() {
        return plugin.getLuckyBlockManager().getAllSpawnedLuckyBlocks();
    }
    
    public static void reloadPlugin() {
        plugin.reload();
    }
}
