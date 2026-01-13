package gg.gianluca.luckyblocks.requirements.processors;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.util.Location;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import com.sk89q.worldguard.protection.regions.RegionContainer;
import gg.gianluca.luckyblocks.requirements.RequirementsProcessor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class WorldGuardProcessor implements RequirementsProcessor {
    
    private final boolean worldGuardEnabled;
    
    public WorldGuardProcessor(boolean worldGuardEnabled) {
        this.worldGuardEnabled = worldGuardEnabled;
    }
    
    @Override
    public boolean checkMatch(@NotNull Player player, @NotNull ConfigurationSection requirement) {
        if (!worldGuardEnabled) {
            return false;
        }
        
        try {
            Location location = BukkitAdapter.adapt(player.getLocation());
            RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
            RegionManager regions = container.get(BukkitAdapter.adapt(player.getWorld()));
            
            if (regions == null) {
                return false;
            }
            
            ApplicableRegionSet set = regions.getApplicableRegions(location.toVector().toBlockPoint());
            
            // Check for specific region names
            List<String> regionNames = requirement.getStringList("regions");
            if (!regionNames.isEmpty()) {
                for (ProtectedRegion region : set) {
                    if (regionNames.stream().anyMatch(name -> region.getId().equalsIgnoreCase(name))) {
                        return true;
                    }
                }
                return false;
            }
            
            // Check for single region name
            String regionName = requirement.getString("region");
            if (regionName != null) {
                for (ProtectedRegion region : set) {
                    if (region.getId().equalsIgnoreCase(regionName)) {
                        return true;
                    }
                }
                return false;
            }
            
            // Check if in ANY region (any-region: true)
            boolean anyRegion = requirement.getBoolean("any-region", false);
            if (anyRegion) {
                return set.size() > 0;
            }
            
            return false;
        } catch (Exception e) {
            return false;
        }
    }
}
