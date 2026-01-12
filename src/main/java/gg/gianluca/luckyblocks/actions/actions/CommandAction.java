package gg.gianluca.luckyblocks.actions.actions;

import gg.gianluca.luckyblocks.actions.Action;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class CommandAction implements Action {
    
    public static void execute(Player player, String command) {
        command = command.replace("%player%", player.getName())
                        .replace("%player_uuid%", player.getUniqueId().toString());
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
    }
}
