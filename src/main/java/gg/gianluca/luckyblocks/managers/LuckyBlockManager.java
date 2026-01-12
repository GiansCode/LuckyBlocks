package gg.gianluca.luckyblocks.managers;

import gg.gianluca.luckyblocks.LuckyBlocksPlugin;
import gg.gianluca.luckyblocks.actions.ActionUtil;
import gg.gianluca.luckyblocks.api.events.LuckyBlockBreakEvent;
import gg.gianluca.luckyblocks.api.events.LuckyBlockExpireEvent;
import gg.gianluca.luckyblocks.api.events.LuckyBlockSpawnEvent;
import gg.gianluca.luckyblocks.models.LuckyBlock;
import gg.gianluca.luckyblocks.models.SpawnedLuckyBlock;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class LuckyBlockManager {
    
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    
    private final LuckyBlocksPlugin plugin;
    private final Map<String, LuckyBlock> luckyBlocks = new ConcurrentHashMap<>();
    private final Map<Location, SpawnedLuckyBlock> spawnedBlocks = new ConcurrentHashMap<>();
    
    public LuckyBlockManager(LuckyBlocksPlugin plugin) {
        this.plugin = plugin;
        loadLuckyBlocks();
        startExpirationTask();
    }
    
    public void loadLuckyBlocks() {
        luckyBlocks.clear();
        
        Map<String, FileConfiguration> blockConfigs = plugin.getConfigurationManager().getBlockConfigs();
        for (Map.Entry<String, FileConfiguration> entry : blockConfigs.entrySet()) {
            String id = entry.getKey();
            FileConfiguration config = entry.getValue();
            
            LuckyBlock luckyBlock = new LuckyBlock(id, config);
            luckyBlocks.put(id, luckyBlock);
        }
    }
    
    public LuckyBlock getLuckyBlock(String id) {
        return luckyBlocks.get(id);
    }
    
    public Collection<LuckyBlock> getAllLuckyBlocks() {
        return new ArrayList<>(luckyBlocks.values());
    }
    
    public void spawnLuckyBlock(Player player, LuckyBlock luckyBlock, Location location) {
        // Check max lucky blocks per player
        int maxBlocks = plugin.getConfigurationManager().getMaxLuckyBlocksPerPlayer();
        if (maxBlocks > 0) {
            long playerBlockCount = spawnedBlocks.values().stream()
                .filter(block -> block.belongsTo(player))
                .count();
            
            if (playerBlockCount >= maxBlocks) {
                String message = plugin.getConfigurationManager().getMessage("max-lucky-blocks-reached")
                    .replace("%max%", String.valueOf(maxBlocks));
                Component component = MINI_MESSAGE.deserialize(message);
                player.sendMessage(component);
                return;
            }
        }
        
        // Call event
        LuckyBlockSpawnEvent event = new LuckyBlockSpawnEvent(player, luckyBlock, location);
        Bukkit.getPluginManager().callEvent(event);
        
        if (event.isCancelled()) {
            return;
        }
        
        // Set block
        location.getBlock().setType(luckyBlock.getBlockType());
        
        // Create spawned block
        SpawnedLuckyBlock spawnedBlock = new SpawnedLuckyBlock(
            player.getUniqueId(),
            luckyBlock,
            location.clone()
        );
        
        spawnedBlocks.put(location.clone(), spawnedBlock);
        
        // Create hologram
        plugin.getHologramManager().createHologram(player, spawnedBlock);
        
        // Execute spawn actions
        ActionUtil.getInstance().executeActions(player, luckyBlock.getSpawnActions());
    }
    
    public void breakLuckyBlock(Player player, SpawnedLuckyBlock spawnedBlock) {
        // Call event
        LuckyBlockBreakEvent event = new LuckyBlockBreakEvent(player, spawnedBlock);
        Bukkit.getPluginManager().callEvent(event);
        
        if (event.isCancelled()) {
            return;
        }
        
        // Remove hologram
        plugin.getHologramManager().removeHologram(spawnedBlock);
        
        // Remove from map
        spawnedBlocks.remove(spawnedBlock.getLocation());
        
        // Execute break actions
        ActionUtil.getInstance().executeActions(player, spawnedBlock.getLuckyBlock().getBreakActions());
    }
    
    public Optional<SpawnedLuckyBlock> getSpawnedLuckyBlock(Location location) {
        return Optional.ofNullable(spawnedBlocks.get(location));
    }
    
    public Collection<SpawnedLuckyBlock> getAllSpawnedLuckyBlocks() {
        return new ArrayList<>(spawnedBlocks.values());
    }
    
    public void clearAllSpawnedBlocks() {
        for (SpawnedLuckyBlock spawnedBlock : new ArrayList<>(spawnedBlocks.values())) {
            plugin.getHologramManager().removeHologram(spawnedBlock);
            spawnedBlock.getLocation().getBlock().setType(org.bukkit.Material.AIR);
        }
        spawnedBlocks.clear();
    }
    
    private void startExpirationTask() {
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            List<SpawnedLuckyBlock> toRemove = new ArrayList<>();
            
            for (SpawnedLuckyBlock spawnedBlock : spawnedBlocks.values()) {
                if (spawnedBlock.hasExpired()) {
                    toRemove.add(spawnedBlock);
                }
            }
            
            for (SpawnedLuckyBlock spawnedBlock : toRemove) {
                expireLuckyBlock(spawnedBlock);
            }
        }, 20L, 20L); // Check every second
    }
    
    private void expireLuckyBlock(SpawnedLuckyBlock spawnedBlock) {
        // Call event
        LuckyBlockExpireEvent event = new LuckyBlockExpireEvent(spawnedBlock);
        Bukkit.getPluginManager().callEvent(event);
        
        // Remove hologram
        plugin.getHologramManager().removeHologram(spawnedBlock);
        
        // Remove block
        spawnedBlock.getLocation().getBlock().setType(org.bukkit.Material.AIR);
        
        // Remove from map
        spawnedBlocks.remove(spawnedBlock.getLocation());
        
        // Send message to player
        Player player = Bukkit.getPlayer(spawnedBlock.getPlayerId());
        if (player != null && player.isOnline()) {
            String message = spawnedBlock.getLuckyBlock().getDespawnMessage();
            if (message != null && !message.isEmpty()) {
                Component component = MINI_MESSAGE.deserialize(message);
                player.sendMessage(component);
            }
        }
    }
}
