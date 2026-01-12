package gg.gianluca.luckyblocks.managers;

import gg.gianluca.luckyblocks.LuckyBlocksPlugin;
import gg.gianluca.luckyblocks.models.SpawnedLuckyBlock;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Display;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;

import java.util.ArrayList;
import java.util.List;

public class HologramManager {
    
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private final LuckyBlocksPlugin plugin;
    
    public HologramManager(LuckyBlocksPlugin plugin) {
        this.plugin = plugin;
        startUpdateTask();
    }
    
    public void createHologram(Player player, SpawnedLuckyBlock spawnedBlock) {
        // Delay hologram creation by 1 tick to ensure block is placed
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            try {
                List<String> parsedLines = parseHologramLines(player, spawnedBlock);
                List<TextDisplay> displayEntities = new ArrayList<>();
                
                // Start from top to bottom (reverse order)
                double yOffset = 1.5 + (parsedLines.size() * 0.25); // Start just above the block
                
                for (String line : parsedLines) {
                    Location displayLocation = spawnedBlock.getLocation().clone().add(0.5, yOffset, 0.5);
                    
                    // Parse MiniMessage
                    Component component = MINI_MESSAGE.deserialize(line);
                    
                    // Spawn TextDisplay entity
                    TextDisplay textDisplay = spawnedBlock.getLocation().getWorld().spawn(displayLocation, TextDisplay.class, display -> {
                        display.text(component);
                        display.setBillboard(Display.Billboard.CENTER);
                        display.setBackgroundColor(org.bukkit.Color.fromARGB(0, 0, 0, 0)); // Transparent background
                        display.setSeeThrough(false);
                        display.setShadowed(true);
                        display.setAlignment(TextDisplay.TextAlignment.CENTER);
                    });
                    
                    displayEntities.add(textDisplay);
                    yOffset -= 0.25; // Move down for next line (tighter spacing)
                }
                
                spawnedBlock.setDisplayEntities(displayEntities);
            } catch (Exception e) {
                if (plugin.getConfigurationManager().isDebugEnabled()) {
                    plugin.getLogger().severe("Failed to create hologram:");
                    e.printStackTrace();
                }
            }
        }, 2L);
    }
    
    public void removeHologram(SpawnedLuckyBlock spawnedBlock) {
        List<TextDisplay> displayEntities = spawnedBlock.getDisplayEntities();
        if (displayEntities != null && !displayEntities.isEmpty()) {
            for (TextDisplay display : displayEntities) {
                if (display != null && display.isValid()) {
                    display.remove();
                }
            }
            displayEntities.clear();
        }
    }
    
    private void startUpdateTask() {
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (SpawnedLuckyBlock spawnedBlock : plugin.getLuckyBlockManager().getAllSpawnedLuckyBlocks()) {
                updateHologram(spawnedBlock);
            }
        }, 20L, 20L); // Update every second
    }
    
    private void updateHologram(SpawnedLuckyBlock spawnedBlock) {
        List<TextDisplay> displayEntities = spawnedBlock.getDisplayEntities();
        if (displayEntities == null || displayEntities.isEmpty()) {
            return;
        }
        
        Player player = Bukkit.getPlayer(spawnedBlock.getPlayerId());
        if (player == null || !player.isOnline()) {
            return;
        }
        
        List<String> parsedLines = parseHologramLines(player, spawnedBlock);
        
        // Update each display entity with new text
        for (int i = 0; i < Math.min(parsedLines.size(), displayEntities.size()); i++) {
            TextDisplay display = displayEntities.get(i);
            if (display != null && display.isValid()) {
                String line = parsedLines.get(i);
                Component component = MINI_MESSAGE.deserialize(line);
                display.text(component);
            }
        }
    }
    
    private List<String> parseHologramLines(Player player, SpawnedLuckyBlock spawnedBlock) {
        List<String> lines = new ArrayList<>();
        
        for (String line : spawnedBlock.getLuckyBlock().getHologramLines()) {
            // Replace countdown placeholder
            line = line.replace("%luckyblocks_countdown%", String.valueOf(spawnedBlock.getSecondsUntilDespawn()));
            
            // Parse PlaceholderAPI
            if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
                line = PlaceholderAPI.setPlaceholders(player, line);
            }
            
            lines.add(line);
        }
        
        return lines;
    }
}
