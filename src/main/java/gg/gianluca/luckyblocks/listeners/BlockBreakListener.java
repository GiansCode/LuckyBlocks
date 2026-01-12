package gg.gianluca.luckyblocks.listeners;

import gg.gianluca.luckyblocks.LuckyBlocksPlugin;
import gg.gianluca.luckyblocks.models.LuckyBlock;
import gg.gianluca.luckyblocks.models.SpawnedLuckyBlock;
import gg.gianluca.luckyblocks.requirements.RequirementsUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

import java.util.Optional;
import java.util.Random;

public class BlockBreakListener implements Listener {
    
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static final Random RANDOM = new Random();
    
    private final LuckyBlocksPlugin plugin;
    
    public BlockBreakListener(LuckyBlocksPlugin plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Location location = event.getBlock().getLocation();
        
        // Check if the broken block is a spawned lucky block
        Optional<SpawnedLuckyBlock> spawnedBlockOpt = plugin.getLuckyBlockManager().getSpawnedLuckyBlock(location);
        
        if (spawnedBlockOpt.isPresent()) {
            SpawnedLuckyBlock spawnedBlock = spawnedBlockOpt.get();
            
            // Check if player owns this lucky block
            if (!spawnedBlock.belongsTo(player)) {
                event.setCancelled(true);
                String message = plugin.getConfigurationManager().getMessage("not-your-block");
                Component component = MINI_MESSAGE.deserialize(message);
                player.sendMessage(component);
                return;
            }
            
            // Prevent the block from dropping
            event.setDropItems(false);
            event.setExpToDrop(0);
            
            // Break the lucky block
            plugin.getLuckyBlockManager().breakLuckyBlock(player, spawnedBlock);
            return;
        }
        
        // Check if a lucky block should spawn
        checkForLuckyBlockSpawn(player, event.getBlock().getType(), location);
    }
    
    private void checkForLuckyBlockSpawn(Player player, Material brokenBlock, Location location) {
        // Set the broken block type in the processor for this check
        plugin.getBlockTypeProcessor().setBrokenBlock(brokenBlock);
        
        for (LuckyBlock luckyBlock : plugin.getLuckyBlockManager().getAllLuckyBlocks()) {
            // Check requirements
            ConfigurationSection requirements = luckyBlock.getRequirements();
            if (requirements != null && !RequirementsUtil.handle(player, requirements)) {
                continue;
            }
            
            // Check spawn chance
            double chance = luckyBlock.getSpawnChance();
            double roll = RANDOM.nextDouble() * 100.0;
            
            if (roll > chance) {
                continue;
            }
            
            // Spawn lucky block (delayed to ensure block break completes)
            LuckyBlock finalLuckyBlock = luckyBlock;
            org.bukkit.Bukkit.getScheduler().runTask(plugin, () -> {
                plugin.getLuckyBlockManager().spawnLuckyBlock(player, finalLuckyBlock, location);
            });
            
            break; // Only spawn one lucky block per break
        }
        
        // Clear the broken block type after checking
        plugin.getBlockTypeProcessor().setBrokenBlock(null);
    }
}
