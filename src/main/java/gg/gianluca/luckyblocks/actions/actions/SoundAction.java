package gg.gianluca.luckyblocks.actions.actions;

import gg.gianluca.luckyblocks.actions.Action;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public class SoundAction implements Action {
    
    public static void execute(Player player, String soundName, double volume, double pitch) {
        if (soundName == null || soundName.trim().isEmpty()) {
            return;
        }
        
        try {
            Sound sound = Sound.valueOf(soundName.trim().toUpperCase().replace(" ", "_"));
            player.playSound(player.getLocation(), sound, (float) volume, (float) pitch);
        } catch (IllegalArgumentException e) {
            // Invalid sound name, silently ignore
        }
    }
}
