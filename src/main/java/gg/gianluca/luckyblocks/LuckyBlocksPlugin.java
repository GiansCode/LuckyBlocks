package gg.gianluca.luckyblocks;

import gg.gianluca.luckyblocks.actions.ActionUtil;
import gg.gianluca.luckyblocks.actions.actions.*;
import gg.gianluca.luckyblocks.api.LuckyBlocksAPI;
import gg.gianluca.luckyblocks.commands.LuckyBlocksCommand;
import gg.gianluca.luckyblocks.listeners.BlockBreakListener;
import gg.gianluca.luckyblocks.managers.ConfigurationManager;
import gg.gianluca.luckyblocks.managers.HologramManager;
import gg.gianluca.luckyblocks.managers.LuckyBlockManager;
import gg.gianluca.luckyblocks.placeholders.LuckyBlocksExpansion;
import gg.gianluca.luckyblocks.requirements.RequirementsUtil;
import gg.gianluca.luckyblocks.requirements.processors.*;
import gg.gianluca.luckyblocks.requirements.processors.BlockTypeProcessor;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public class LuckyBlocksPlugin extends JavaPlugin {
    
    private ConfigurationManager configurationManager;
    private LuckyBlockManager luckyBlockManager;
    private HologramManager hologramManager;
    private ActionUtil actionUtil;
    private Economy economy;
    private BlockTypeProcessor blockTypeProcessor;
    
    @Override
    public void onEnable() {
        // Initialize API
        LuckyBlocksAPI.setPlugin(this);
        
        // Setup Vault
        setupVault();
        
        // Initialize managers
        configurationManager = new ConfigurationManager(this);
        luckyBlockManager = new LuckyBlockManager(this);
        hologramManager = new HologramManager(this);
        
        // Initialize ActionUtil
        actionUtil = ActionUtil.init(this);
        registerActions();
        
        // Register requirements processors
        registerRequirementsProcessors();
        
        // Register listeners
        Bukkit.getPluginManager().registerEvents(new BlockBreakListener(this), this);
        
        // Register commands
        PluginCommand command = getCommand("luckyblocks");
        if (command != null) {
            LuckyBlocksCommand luckyBlocksCommand = new LuckyBlocksCommand(this);
            command.setExecutor(luckyBlocksCommand);
            command.setTabCompleter(luckyBlocksCommand);
        }
        
        // Register PlaceholderAPI expansion
        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            new LuckyBlocksExpansion(this).register();
        }
        
        getLogger().info("LuckyBlocks has been enabled!");
    }
    
    @Override
    public void onDisable() {
        // Clear all spawned lucky blocks
        if (luckyBlockManager != null) {
            luckyBlockManager.clearAllSpawnedBlocks();
        }
        
        // Unregister requirements
        RequirementsUtil.unregisterAll();
        
        getLogger().info("LuckyBlocks has been disabled!");
    }
    
    private void setupVault() {
        if (Bukkit.getPluginManager().isPluginEnabled("Vault")) {
            RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
            if (rsp != null) {
                economy = rsp.getProvider();
                getLogger().info("Vault economy integration enabled!");
            }
        }
    }
    
    private void registerActions() {
        actionUtil.registerActionClass(MessageAction.class, "MESSAGE", String.class);
        actionUtil.registerActionClass(BroadcastAction.class, "BROADCAST", String.class);
        actionUtil.registerActionClass(CommandAction.class, "COMMAND", String.class);
        actionUtil.registerActionClass(PlayerCommandAction.class, "PLAYERCOMMAND", String.class);
        actionUtil.registerActionClass(SoundAction.class, "SOUND", String.class, double.class, double.class);
        actionUtil.registerActionClass(TitleAction.class, "TITLE", String.class, String.class, int.class, int.class, int.class);
        actionUtil.registerActionClass(TitleAction.class, "TITLEMESSAGE", String.class, String.class, int.class, int.class, int.class);
        actionUtil.registerActionClass(ActionBarAction.class, "ACTIONBAR", String.class);
        actionUtil.registerActionClass(ActionBarAction.class, "ACTIONBARMESSAGE", String.class);
    }
    
    private void registerRequirementsProcessors() {
        RequirementsUtil.registerProcessor("PERMISSION", new PermissionProcessor());
        RequirementsUtil.registerProcessor("WORLD", new WorldProcessor());
        RequirementsUtil.registerProcessor("REGEX", new RegexProcessor());
        
        // Block type processor for checking broken blocks
        blockTypeProcessor = new BlockTypeProcessor();
        RequirementsUtil.registerProcessor("BLOCK_TYPE", blockTypeProcessor);
        
        if (economy != null) {
            RequirementsUtil.registerProcessor("MONEY", new MoneyProcessor(economy));
        }
        
        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            RequirementsUtil.registerProcessor("PLACEHOLDER", new PlaceholderProcessor());
        }
        
        if (Bukkit.getPluginManager().isPluginEnabled("WorldGuard")) {
            RequirementsUtil.registerProcessor("WORLDGUARD", new WorldGuardProcessor(true));
            getLogger().info("WorldGuard integration enabled!");
        }
    }
    
    public void reload() {
        // Clear all spawned blocks
        luckyBlockManager.clearAllSpawnedBlocks();
        
        // Reload configurations
        configurationManager.loadConfigurations();
        luckyBlockManager.loadLuckyBlocks();
        
        getLogger().info("Plugin reloaded successfully!");
    }
    
    public ConfigurationManager getConfigurationManager() {
        return configurationManager;
    }
    
    public LuckyBlockManager getLuckyBlockManager() {
        return luckyBlockManager;
    }
    
    public HologramManager getHologramManager() {
        return hologramManager;
    }
    
    public Economy getEconomy() {
        return economy;
    }
    
    public BlockTypeProcessor getBlockTypeProcessor() {
        return blockTypeProcessor;
    }
}
