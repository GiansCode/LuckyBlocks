package gg.gianluca.luckyblocks.requirements.processors;

import gg.gianluca.luckyblocks.requirements.RequirementsProcessor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class PermissionProcessor implements RequirementsProcessor {
    
    @Override
    public boolean checkMatch(@NotNull Player player, @NotNull ConfigurationSection requirement) {
        String permission = requirement.getString("permission");
        if (permission == null) {
            return false;
        }
        return player.hasPermission(permission);
    }
}
