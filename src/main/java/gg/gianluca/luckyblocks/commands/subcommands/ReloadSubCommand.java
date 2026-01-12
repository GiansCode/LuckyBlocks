package gg.gianluca.luckyblocks.commands.subcommands;

import gg.gianluca.luckyblocks.LuckyBlocksPlugin;
import gg.gianluca.luckyblocks.commands.SubCommand;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;

public class ReloadSubCommand implements SubCommand {
    
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    
    private final LuckyBlocksPlugin plugin;
    
    public ReloadSubCommand(LuckyBlocksPlugin plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public void execute(CommandSender sender, String[] args) {
        plugin.reload();
        
        String message = plugin.getConfigurationManager().getMessage("reload-success");
        sender.sendMessage(MINI_MESSAGE.deserialize(message));
    }
    
    @Override
    public String getPermission() {
        return "luckyblocks.command.reload";
    }
}
