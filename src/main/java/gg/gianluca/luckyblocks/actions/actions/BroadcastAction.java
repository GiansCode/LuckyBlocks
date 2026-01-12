package gg.gianluca.luckyblocks.actions.actions;

import gg.gianluca.luckyblocks.actions.Action;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class BroadcastAction implements Action {
    
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    
    public static void execute(Player player, String message) {
        Component component = MINI_MESSAGE.deserialize(message);
        Bukkit.getServer().sendMessage(component);
    }
}
