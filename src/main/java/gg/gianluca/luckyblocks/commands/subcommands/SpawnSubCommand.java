package gg.gianluca.luckyblocks.commands.subcommands;

import gg.gianluca.luckyblocks.LuckyBlocksPlugin;
import gg.gianluca.luckyblocks.commands.SubCommand;
import gg.gianluca.luckyblocks.models.LuckyBlock;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.stream.Collectors;

public class SpawnSubCommand implements SubCommand {
    
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    
    private final LuckyBlocksPlugin plugin;
    
    public SpawnSubCommand(LuckyBlocksPlugin plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            String message = plugin.getConfigurationManager().getMessage("player-only");
            sender.sendMessage(MINI_MESSAGE.deserialize(message));
            return;
        }
        
        if (args.length < 1) {
            String message = plugin.getConfigurationManager().getMessage("spawn-usage");
            sender.sendMessage(MINI_MESSAGE.deserialize(message));
            return;
        }
        
        String blockId = args[0];
        LuckyBlock luckyBlock = plugin.getLuckyBlockManager().getLuckyBlock(blockId);
        
        if (luckyBlock == null) {
            String message = plugin.getConfigurationManager().getMessage("lucky-block-not-found")
                .replace("%block%", blockId);
            sender.sendMessage(MINI_MESSAGE.deserialize(message));
            return;
        }
        
        plugin.getLuckyBlockManager().spawnLuckyBlock(player, luckyBlock, player.getLocation().getBlock().getLocation());
        
        String message = plugin.getConfigurationManager().getMessage("spawn-success")
            .replace("%block%", blockId);
        sender.sendMessage(MINI_MESSAGE.deserialize(message));
    }
    
    @Override
    public List<String> tabComplete(CommandSender sender, String[] args) {
        if (args.length == 1) {
            return plugin.getLuckyBlockManager().getAllLuckyBlocks().stream()
                .map(LuckyBlock::getId)
                .filter(id -> id.toLowerCase().startsWith(args[0].toLowerCase()))
                .collect(Collectors.toList());
        }
        return List.of();
    }
    
    @Override
    public String getPermission() {
        return "luckyblocks.command.spawn";
    }
}
