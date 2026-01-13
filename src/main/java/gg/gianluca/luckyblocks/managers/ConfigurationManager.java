package gg.gianluca.luckyblocks.managers;

import gg.gianluca.luckyblocks.LuckyBlocksPlugin;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConfigurationManager {
    
    private final LuckyBlocksPlugin plugin;
    private final File blocksFolder;
    private final Map<String, FileConfiguration> blockConfigs = new HashMap<>();
    private FileConfiguration messagesConfig;
    private FileConfiguration config;
    
    public ConfigurationManager(LuckyBlocksPlugin plugin) {
        this.plugin = plugin;
        this.blocksFolder = new File(plugin.getDataFolder(), "blocks");
        
        if (!blocksFolder.exists()) {
            blocksFolder.mkdirs();
        }
        
        loadConfigurations();
    }
    
    public void loadConfigurations() {
        blockConfigs.clear();
        
        // Load config.yml
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        config = plugin.getConfig();
        
        // Load messages.yml
        File messagesFile = new File(plugin.getDataFolder(), "messages.yml");
        if (!messagesFile.exists()) {
            plugin.saveResource("messages.yml", false);
        }
        messagesConfig = YamlConfiguration.loadConfiguration(messagesFile);
        
        // Create example blocks if blocks folder is empty
        File[] blockFiles = blocksFolder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (blockFiles == null || blockFiles.length == 0) {
            createExampleBlocks();
        }
        
        // Load all block configurations
        blockFiles = blocksFolder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (blockFiles != null) {
            for (File file : blockFiles) {
                String id = file.getName().replace(".yml", "");
                FileConfiguration config = YamlConfiguration.loadConfiguration(file);
                blockConfigs.put(id, config);
            }
        }
    }
    
    private void createExampleBlocks() {
        createOverworldStoneBlock();
        createNetherBlock();
        createAdvancedBlock();
        createWorldGuardBlock();
    }
    
    private void createOverworldStoneBlock() {
        File file = new File(blocksFolder, "overworld_stone.yml");
        if (file.exists()) return; // Don't overwrite existing configs
        
        try {
            java.io.FileWriter writer = new java.io.FileWriter(file);
            writer.write("# ====================================\n");
            writer.write("#   Overworld Stone Lucky Block\n");
            writer.write("# ====================================\n");
            writer.write("# This lucky block spawns when breaking STONE in the overworld\n");
            writer.write("# It has a 95% chance to spawn and despawns after 5 minutes\n");
            writer.write("\n");
            writer.write("# Block Settings\n");
            writer.write("# The material that will be placed in the world\n");
            writer.write("block-type: GOLD_BLOCK\n");
            writer.write("\n");
            writer.write("# Chance for this lucky block to spawn (0-100)\n");
            writer.write("spawn-chance: 95.0\n");
            writer.write("\n");
            writer.write("# Time in seconds before the lucky block despawns\n");
            writer.write("despawn-time: 300\n");
            writer.write("\n");
            writer.write("# Message sent to player when the lucky block despawns (MiniMessage format)\n");
            writer.write("despawn-message: '<red>Your lucky block has despawned!'\n");
            writer.write("\n");
            writer.write("# Requirements - All must be met for the lucky block to spawn\n");
            writer.write("requirements:\n");
            writer.write("  # World requirement - must be in the overworld\n");
            writer.write("  world:\n");
            writer.write("    type: WORLD\n");
            writer.write("    environment: NORMAL  # NORMAL = overworld, NETHER = nether, THE_END = end\n");
            writer.write("  \n");
            writer.write("  # Block type requirement - can break multiple block types\n");
            writer.write("  # Use 'material' for single block, 'materials' for multiple, or 'regex' for pattern\n");
            writer.write("  block:\n");
            writer.write("    type: BLOCK_TYPE\n");
            writer.write("    materials:\n");
            writer.write("      - STONE\n");
            writer.write("      - COBBLESTONE\n");
            writer.write("      - ANDESITE\n");
            writer.write("      - DIORITE\n");
            writer.write("      - GRANITE\n");
            writer.write("\n");
            writer.write("# Hologram displayed above the lucky block\n");
            writer.write("# Supports MiniMessage formatting and PlaceholderAPI placeholders\n");
            writer.write("hologram:\n");
            writer.write("  - '<gold><bold>Lucky Block'\n");
            writer.write("  - '<yellow>Owner: <white>%player_name%'\n");
            writer.write("  - '<gray>Despawns in: <white>%luckyblocks_countdown% seconds'\n");
            writer.write("\n");
            writer.write("# Actions executed when the lucky block spawns\n");
            writer.write("# Format: [ACTION_TYPE] arguments separated by ~~\n");
            writer.write("spawn-actions:\n");
            writer.write("  - '[MESSAGE] <green>A lucky block has spawned!'\n");
            writer.write("  - '[SOUND] ENTITY_EXPERIENCE_ORB_PICKUP~~1.0~~1.0'\n");
            writer.write("  - '[TITLE] <gold><bold>Lucky Block!~~<yellow>Break it to get rewards!~~20~~60~~20'\n");
            writer.write("  - '[ACTIONBAR] <gold>⭐ Lucky Block Spawned! ⭐'\n");
            writer.write("\n");
            writer.write("# Actions executed when the player breaks the lucky block\n");
            writer.write("# Available modifiers:\n");
            writer.write("#   {chance:X} - X% chance to execute (0-100)\n");
            writer.write("#   {delay:X}  - Delay X ticks before executing (20 ticks = 1 second)\n");
            writer.write("# Available actions: MESSAGE, BROADCAST, COMMAND, PLAYERCOMMAND, SOUND, TITLE, ACTIONBAR\n");
            writer.write("break-actions:\n");
            writer.write("  # Always execute\n");
            writer.write("  - '[MESSAGE] <green>You opened a lucky block!'\n");
            writer.write("  - '[SOUND] ENTITY_PLAYER_LEVELUP~~1.0~~1.0'\n");
            writer.write("  - '[COMMAND] give %player% diamond 5'\n");
            writer.write("  \n");
            writer.write("  # Chance-based rewards\n");
            writer.write("  - '[COMMAND] {chance:50} give %player% diamond 3'\n");
            writer.write("  - '[COMMAND] {chance:25} give %player% emerald 2'\n");
            writer.write("  \n");
            writer.write("  # Delayed rewards\n");
            writer.write("  - '[COMMAND] {delay:20} eco give %player% 1000'\n");
            writer.write("  - '[MESSAGE] {delay:40} <gold>+$1000!'\n");
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private void createNetherBlock() {
        File file = new File(blocksFolder, "nether_any.yml");
        if (file.exists()) return;
        
        try {
            java.io.FileWriter writer = new java.io.FileWriter(file);
            writer.write("# ====================================\n");
            writer.write("#     Nether Any Block Lucky Box\n");
            writer.write("# ====================================\n");
            writer.write("# This lucky block spawns when breaking ANY block in the nether\n");
            writer.write("# Only 10% spawn chance - very rare!\n");
            writer.write("# Despawns after 3 minutes\n");
            writer.write("\n");
            writer.write("# Block Settings\n");
            writer.write("block-type: EMERALD_BLOCK\n");
            writer.write("spawn-chance: 10.0\n");
            writer.write("despawn-time: 180\n");
            writer.write("despawn-message: '<red>Your rare lucky block has despawned!'\n");
            writer.write("\n");
            writer.write("# Requirements\n");
            writer.write("requirements:\n");
            writer.write("  # Only spawn in the nether (no block type requirement = any block works)\n");
            writer.write("  world:\n");
            writer.write("    type: WORLD\n");
            writer.write("    environment: NETHER\n");
            writer.write("\n");
            writer.write("# Hologram\n");
            writer.write("hologram:\n");
            writer.write("  - '<green><bold>Rare Lucky Block'\n");
            writer.write("  - '<yellow>Owner: <white>%player_name%'\n");
            writer.write("  - '<gray>Despawns in: <white>%luckyblocks_countdown% seconds'\n");
            writer.write("\n");
            writer.write("# Spawn Actions\n");
            writer.write("spawn-actions:\n");
            writer.write("  - '[MESSAGE] <gold>A rare lucky block has spawned!'\n");
            writer.write("  - '[SOUND] ENTITY_ENDER_DRAGON_GROWL~~1.0~~1.5'\n");
            writer.write("  - '[TITLE] <green><bold>Rare Lucky Block!~~<yellow>You''re lucky!~~20~~60~~20'\n");
            writer.write("\n");
            writer.write("# Break Actions - Rare rewards with chances and delays\n");
            writer.write("break-actions:\n");
            writer.write("  # Base rewards\n");
            writer.write("  - '[MESSAGE] <gold>You opened a rare lucky block!'\n");
            writer.write("  - '[SOUND] UI_TOAST_CHALLENGE_COMPLETE~~1.0~~1.0'\n");
            writer.write("  - '[COMMAND] give %player% emerald 10'\n");
            writer.write("  \n");
            writer.write("  # Chance-based rare items\n");
            writer.write("  - '[COMMAND] {chance:75} give %player% ancient_debris 2'\n");
            writer.write("  - '[COMMAND] {chance:50} give %player% netherite_scrap 1'\n");
            writer.write("  - '[COMMAND] {chance:25} give %player% enchanted_golden_apple 1'\n");
            writer.write("  \n");
            writer.write("  # Delayed rewards\n");
            writer.write("  - '[COMMAND] {delay:20} eco give %player% 5000'\n");
            writer.write("  - '[MESSAGE] {delay:40} <gold><bold>+$5000!'\n");
            writer.write("  - '[TITLE] {delay:60} <green>Bonus!~~<yellow>Extra rewards!~~10~~40~~10'\n");
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private void createAdvancedBlock() {
        File file = new File(blocksFolder, "advanced_example.yml");
        if (file.exists()) return;
        
        try {
            java.io.FileWriter writer = new java.io.FileWriter(file);
            writer.write("# ====================================\n");
            writer.write("#    Advanced Lucky Block Example\n");
            writer.write("# ====================================\n");
            writer.write("# This example showcases complex requirements:\n");
            writer.write("# - Multiple block types (using regex)\n");
            writer.write("# - Permission requirement\n");
            writer.write("# - Complex action chains with chances and delays\n");
            writer.write("\n");
            writer.write("# Block Settings\n");
            writer.write("block-type: DIAMOND_BLOCK\n");
            writer.write("spawn-chance: 50.0\n");
            writer.write("despawn-time: 240\n");
            writer.write("despawn-message: '<red><bold>Your diamond lucky block has expired!'\n");
            writer.write("\n");
            writer.write("# Requirements - ALL must be met\n");
            writer.write("requirements:\n");
            writer.write("  # World requirement\n");
            writer.write("  world:\n");
            writer.write("    type: WORLD\n");
            writer.write("    environment: NORMAL\n");
            writer.write("  \n");
            writer.write("  # Block type with regex - matches any ore block\n");
            writer.write("  # Examples: DIAMOND_ORE, IRON_ORE, GOLD_ORE, etc.\n");
            writer.write("  block:\n");
            writer.write("    type: BLOCK_TYPE\n");
            writer.write("    regex: '.*_ORE'\n");
            writer.write("  \n");
            writer.write("  # Permission requirement - player must have this permission\n");
            writer.write("  permission:\n");
            writer.write("    type: PERMISSION\n");
            writer.write("    permission: 'luckyblocks.vip'\n");
            writer.write("\n");
            writer.write("# Hologram\n");
            writer.write("hologram:\n");
            writer.write("  - '<aqua><bold>⭐ VIP Lucky Block ⭐'\n");
            writer.write("  - '<yellow>Owner: <white>%player_name%'\n");
            writer.write("  - '<gray>Time left: <white>%luckyblocks_countdown%s'\n");
            writer.write("\n");
            writer.write("# Spawn Actions\n");
            writer.write("spawn-actions:\n");
            writer.write("  - '[MESSAGE] <aqua><bold>⭐ VIP Lucky Block spawned!'\n");
            writer.write("  - '[SOUND] BLOCK_BEACON_ACTIVATE~~1.0~~1.0'\n");
            writer.write("  - '[TITLE] <aqua><bold>VIP Lucky Block!~~<white>Premium rewards await!~~20~~60~~20'\n");
            writer.write("\n");
            writer.write("# Break Actions - Complex tiered reward system\n");
            writer.write("break-actions:\n");
            writer.write("  # Immediate rewards\n");
            writer.write("  - '[MESSAGE] <aqua>Opening VIP Lucky Block...'\n");
            writer.write("  - '[SOUND] BLOCK_BEACON_DEACTIVATE~~1.0~~1.0'\n");
            writer.write("  - '[COMMAND] give %player% diamond 10'\n");
            writer.write("  \n");
            writer.write("  # Tier 1 rewards (high chance)\n");
            writer.write("  - '[COMMAND] {chance:80} give %player% emerald 5'\n");
            writer.write("  - '[COMMAND] {chance:70} give %player% gold_ingot 16'\n");
            writer.write("  \n");
            writer.write("  # Tier 2 rewards (medium chance)\n");
            writer.write("  - '[COMMAND] {chance:50} give %player% netherite_ingot 1'\n");
            writer.write("  - '[COMMAND] {chance:40} give %player% enchanted_golden_apple 2'\n");
            writer.write("  \n");
            writer.write("  # Tier 3 rewards (low chance - rare items!)\n");
            writer.write("  - '[COMMAND] {chance:25} give %player% elytra 1'\n");
            writer.write("  - '[COMMAND] {chance:15} give %player% nether_star 1'\n");
            writer.write("  - '[COMMAND] {chance:10} give %player% dragon_egg 1'\n");
            writer.write("  \n");
            writer.write("  # Delayed rewards create suspense!\n");
            writer.write("  - '[MESSAGE] {delay:20} <green>Processing rewards...'\n");
            writer.write("  - '[COMMAND] {delay:40} eco give %player% 10000'\n");
            writer.write("  - '[MESSAGE] {delay:60} <gold><bold>+$10,000!'\n");
            writer.write("  - '[TITLE] {delay:80} <aqua>Complete!~~<white>All rewards granted!~~10~~30~~10'\n");
            writer.write("  - '[SOUND] {delay:80} ENTITY_PLAYER_LEVELUP~~1.0~~2.0'\n");
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public Map<String, FileConfiguration> getBlockConfigs() {
        return new HashMap<>(blockConfigs);
    }
    
    public FileConfiguration getMessagesConfig() {
        return messagesConfig;
    }
    
    public String getMessage(String path) {
        return messagesConfig.getString(path, "Message not found: " + path);
    }
    
    public int getMaxLuckyBlocksPerPlayer() {
        return config.getInt("max-lucky-blocks-per-player", 3);
    }
    
    public boolean isDebugEnabled() {
        return config.getBoolean("settings.debug", false);
    }
    
    private void createWorldGuardBlock() {
        File file = new File(blocksFolder, "worldguard_example.yml");
        if (file.exists()) return;
        
        try {
            java.io.FileWriter writer = new java.io.FileWriter(file);
            writer.write("# ====================================\n");
            writer.write("#   WorldGuard Region Lucky Block\n");
            writer.write("# ====================================\n");
            writer.write("# This lucky block spawns when breaking blocks within WorldGuard regions\n");
            writer.write("# Shows how to use WorldGuard integration with multiple block types\n");
            writer.write("\n");
            writer.write("# Block Settings\n");
            writer.write("block-type: GOLD_BLOCK\n");
            writer.write("spawn-chance: 75.0\n");
            writer.write("despawn-time: 150\n");
            writer.write("despawn-message: '<gold>Your regional lucky block has despawned!'\n");
            writer.write("\n");
            writer.write("# Requirements\n");
            writer.write("requirements:\n");
            writer.write("  # WorldGuard requirement - OPTION 1: Specific region(s)\n");
            writer.write("  # Uncomment to require player to be in one of these regions:\n");
            writer.write("  # region:\n");
            writer.write("  #   type: WORLDGUARD\n");
            writer.write("  #   regions:\n");
            writer.write("  #     - mining_area\n");
            writer.write("  #     - quarry\n");
            writer.write("  #     - resource_zone\n");
            writer.write("  \n");
            writer.write("  # WorldGuard requirement - OPTION 2: ANY region (used in this example)\n");
            writer.write("  # This makes lucky blocks spawn only in ANY protected region\n");
            writer.write("  region:\n");
            writer.write("    type: WORLDGUARD\n");
            writer.write("    any-region: true  # Player must be in ANY region\n");
            writer.write("  \n");
            writer.write("  # Multiple block types requirement\n");
            writer.write("  # Accepts ANY of these block types\n");
            writer.write("  block:\n");
            writer.write("    type: BLOCK_TYPE\n");
            writer.write("    materials:\n");
            writer.write("      - STONE\n");
            writer.write("      - DEEPSLATE\n");
            writer.write("      - COBBLESTONE\n");
            writer.write("      - DIRT\n");
            writer.write("      - GRAVEL\n");
            writer.write("      - SAND\n");
            writer.write("  \n");
            writer.write("  # Optional: World requirement\n");
            writer.write("  world:\n");
            writer.write("    type: WORLD\n");
            writer.write("    environment: NORMAL\n");
            writer.write("\n");
            writer.write("# Hologram\n");
            writer.write("hologram:\n");
            writer.write("  - '<gold><bold>Regional Lucky Block'\n");
            writer.write("  - '<yellow>Owner: <white>%player_name%'\n");
            writer.write("  - '<gray>Despawns in: <white>%luckyblocks_countdown%s'\n");
            writer.write("\n");
            writer.write("# Spawn Actions\n");
            writer.write("spawn-actions:\n");
            writer.write("  - '[MESSAGE] <gold>A lucky block has spawned in your region!'\n");
            writer.write("  - '[SOUND] BLOCK_NOTE_BLOCK_BELL~~1.0~~1.5'\n");
            writer.write("  - '[TITLE] <gold><bold>Lucky Block!~~<yellow>Protected region bonus!~~20~~60~~20'\n");
            writer.write("\n");
            writer.write("# Break Actions\n");
            writer.write("break-actions:\n");
            writer.write("  - '[MESSAGE] <green>Regional lucky block opened!'\n");
            writer.write("  - '[SOUND] ENTITY_PLAYER_LEVELUP~~1.0~~1.0'\n");
            writer.write("  - '[COMMAND] give %player% diamond 8'\n");
            writer.write("  \n");
            writer.write("  # Chance-based rewards\n");
            writer.write("  - '[COMMAND] {chance:60} give %player% gold_ingot 16'\n");
            writer.write("  - '[COMMAND] {chance:40} give %player% emerald 4'\n");
            writer.write("  - '[COMMAND] {chance:30} give %player% enchanted_golden_apple 1'\n");
            writer.write("  \n");
            writer.write("  # Delayed money reward\n");
            writer.write("  - '[COMMAND] {delay:20} eco give %player% 2500'\n");
            writer.write("  - '[MESSAGE] {delay:40} <gold>+$2,500 region bonus!'\n");
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
