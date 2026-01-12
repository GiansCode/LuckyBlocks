package gg.gianluca.luckyblocks.actions.actions;

import gg.gianluca.luckyblocks.actions.Action;
import org.bukkit.entity.Player;

public class PlayerCommandAction implements Action {
    
    public static void execute(Player player, String command) {
        player.performCommand(command);
    }
}
