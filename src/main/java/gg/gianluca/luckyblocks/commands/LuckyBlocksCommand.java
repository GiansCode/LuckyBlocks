package gg.gianluca.luckyblocks.commands;

import gg.gianluca.luckyblocks.LuckyBlocksPlugin;
import gg.gianluca.luckyblocks.commands.subcommands.*;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

public class LuckyBlocksCommand implements CommandExecutor, TabCompleter {
    
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    
    private final LuckyBlocksPlugin plugin;
    private final Map<String, SubCommand> subCommands = new LinkedHashMap<>();
    
    public LuckyBlocksCommand(LuckyBlocksPlugin plugin) {
        this.plugin = plugin;
        registerSubCommands();
    }
    
    private void registerSubCommands() {
        subCommands.put("list", new ListSubCommand(plugin));
        subCommands.put("reload", new ReloadSubCommand(plugin));
        subCommands.put("spawn", new SpawnSubCommand(plugin));
    }
    
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("luckyblocks.command")) {
            String message = plugin.getConfigurationManager().getMessage("no-permission");
            sender.sendMessage(MINI_MESSAGE.deserialize(message));
            return true;
        }
        
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }
        
        String subCommandName = args[0].toLowerCase();
        SubCommand subCommand = subCommands.get(subCommandName);
        
        if (subCommand == null) {
            String message = plugin.getConfigurationManager().getMessage("unknown-command");
            sender.sendMessage(MINI_MESSAGE.deserialize(message));
            return true;
        }
        
        if (!sender.hasPermission(subCommand.getPermission())) {
            String message = plugin.getConfigurationManager().getMessage("no-permission");
            sender.sendMessage(MINI_MESSAGE.deserialize(message));
            return true;
        }
        
        String[] subArgs = Arrays.copyOfRange(args, 1, args.length);
        subCommand.execute(sender, subArgs);
        
        return true;
    }
    
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (!sender.hasPermission("luckyblocks.command")) {
            return Collections.emptyList();
        }
        
        if (args.length == 1) {
            return subCommands.keySet().stream()
                .filter(name -> sender.hasPermission(subCommands.get(name).getPermission()))
                .filter(name -> name.toLowerCase().startsWith(args[0].toLowerCase()))
                .collect(Collectors.toList());
        }
        
        if (args.length > 1) {
            String subCommandName = args[0].toLowerCase();
            SubCommand subCommand = subCommands.get(subCommandName);
            
            if (subCommand != null && sender.hasPermission(subCommand.getPermission())) {
                String[] subArgs = Arrays.copyOfRange(args, 1, args.length);
                return subCommand.tabComplete(sender, subArgs);
            }
        }
        
        return Collections.emptyList();
    }
    
    private void sendHelp(CommandSender sender) {
        sender.sendMessage(MINI_MESSAGE.deserialize("<gold><bold>Lucky Blocks Commands:"));
        sender.sendMessage(MINI_MESSAGE.deserialize("<yellow>/luckyblocks list <gray>- List all lucky blocks"));
        sender.sendMessage(MINI_MESSAGE.deserialize("<yellow>/luckyblocks reload <gray>- Reload the plugin"));
        sender.sendMessage(MINI_MESSAGE.deserialize("<yellow>/luckyblocks spawn <block> <gray>- Spawn a lucky block"));
    }
}
