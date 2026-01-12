package gg.gianluca.luckyblocks.commands.subcommands;

import gg.gianluca.luckyblocks.LuckyBlocksPlugin;
import gg.gianluca.luckyblocks.commands.SubCommand;
import gg.gianluca.luckyblocks.models.LuckyBlock;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;

import java.util.Collection;

public class ListSubCommand implements SubCommand {
    
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    
    private final LuckyBlocksPlugin plugin;
    
    public ListSubCommand(LuckyBlocksPlugin plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public void execute(CommandSender sender, String[] args) {
        Collection<LuckyBlock> luckyBlocks = plugin.getLuckyBlockManager().getAllLuckyBlocks();
        
        if (luckyBlocks.isEmpty()) {
            String message = plugin.getConfigurationManager().getMessage("no-lucky-blocks");
            sender.sendMessage(MINI_MESSAGE.deserialize(message));
            return;
        }
        
        sender.sendMessage(MINI_MESSAGE.deserialize("<gold><bold>Lucky Blocks <gray>(" + luckyBlocks.size() + "):"));
        
        for (LuckyBlock luckyBlock : luckyBlocks) {
            sender.sendMessage(MINI_MESSAGE.deserialize(
                "<yellow>- " + luckyBlock.getId() + " <gray>(" + luckyBlock.getBlockType() + ", " + luckyBlock.getSpawnChance() + "%)"
            ));
        }
    }
    
    @Override
    public String getPermission() {
        return "luckyblocks.command.list";
    }
}
