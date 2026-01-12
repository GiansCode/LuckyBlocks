package gg.gianluca.luckyblocks.requirements;

import org.bukkit.entity.Player;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public class RequirementsUtil {
    
    private static final Map<String, RequirementsProcessor> PROCESSORS = new HashMap<>();
    
    public static void registerProcessor(@NotNull String key, @NotNull RequirementsProcessor processor) {
        PROCESSORS.put(key.toUpperCase(), processor);
    }
    
    public static boolean handle(@NotNull Player player, @NotNull ConfigurationSection requirementsSection) {
        if (requirementsSection == null) {
            return true;
        }
        
        for (String key : requirementsSection.getKeys(false)) {
            if (!requirementsSection.isConfigurationSection(key)) {
                continue;
            }
            
            ConfigurationSection requirement = requirementsSection.getConfigurationSection(key);
            if (requirement == null) {
                continue;
            }
            
            String type = requirement.getString("type");
            if (type == null) {
                continue;
            }
            
            RequirementsProcessor processor = PROCESSORS.get(type.toUpperCase());
            if (processor == null) {
                continue;
            }
            
            boolean invert = requirement.getBoolean("invert", false);
            boolean result = processor.checkMatch(player, requirement);
            
            if (invert) {
                result = !result;
            }
            
            if (!result) {
                return false;
            }
        }
        
        return true;
    }
    
    public static void unregisterAll() {
        PROCESSORS.clear();
    }
}
