package gg.gianluca.luckyblocks.requirements.processors;

import gg.gianluca.luckyblocks.requirements.RequirementsProcessor;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class WorldProcessor implements RequirementsProcessor {
    
    @Override
    public boolean checkMatch(@NotNull Player player, @NotNull ConfigurationSection requirement) {
        World playerWorld = player.getWorld();
        String playerWorldName = playerWorld.getName();
        String playerEnvironment = playerWorld.getEnvironment().name();
        
        // Check by world names (list)
        List<String> worlds = requirement.getStringList("worlds");
        if (!worlds.isEmpty()) {
            return worlds.stream().anyMatch(world -> 
                playerWorldName.equalsIgnoreCase(world) || 
                playerEnvironment.equalsIgnoreCase(world)
            );
        }
        
        // Check by single world name
        String world = requirement.getString("world");
        if (world != null) {
            return playerWorldName.equalsIgnoreCase(world) || 
                   playerEnvironment.equalsIgnoreCase(world);
        }
        
        // Check by environment (NORMAL, NETHER, THE_END)
        String environment = requirement.getString("environment");
        if (environment != null) {
            return playerEnvironment.equalsIgnoreCase(environment);
        }
        
        // Check by list of environments
        List<String> environments = requirement.getStringList("environments");
        if (!environments.isEmpty()) {
            return environments.stream().anyMatch(env -> 
                playerEnvironment.equalsIgnoreCase(env)
            );
        }
        
        // No valid configuration found
        return false;
    }
}
