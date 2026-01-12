package gg.gianluca.luckyblocks.requirements.processors;

import gg.gianluca.luckyblocks.requirements.RequirementsProcessor;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class RegexProcessor implements RequirementsProcessor {
    
    @Override
    public boolean checkMatch(@NotNull Player player, @NotNull ConfigurationSection requirement) {
        String input = requirement.getString("input");
        String regex = requirement.getString("regex");
        
        if (input == null || regex == null) {
            return false;
        }
        
        // Parse PlaceholderAPI if available
        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            input = PlaceholderAPI.setPlaceholders(player, input);
        }
        
        try {
            Pattern pattern = Pattern.compile(regex);
            return pattern.matcher(input).matches();
        } catch (PatternSyntaxException e) {
            return false;
        }
    }
}
