package gg.gianluca.luckyblocks.requirements.processors;

import gg.gianluca.luckyblocks.requirements.RequirementsProcessor;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class PlaceholderProcessor implements RequirementsProcessor {
    
    @Override
    public boolean checkMatch(@NotNull Player player, @NotNull ConfigurationSection requirement) {
        String placeholder = requirement.getString("placeholder");
        String value = requirement.getString("value");
        
        if (placeholder == null || value == null) {
            return false;
        }
        
        String parsed = PlaceholderAPI.setPlaceholders(player, placeholder);
        return parsed.equals(value);
    }
}
