package gg.gianluca.luckyblocks.requirements.processors;

import gg.gianluca.luckyblocks.requirements.RequirementsProcessor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class BlockTypeProcessor implements RequirementsProcessor {
    
    private Material brokenBlock;
    
    public BlockTypeProcessor() {
    }
    
    public void setBrokenBlock(Material brokenBlock) {
        this.brokenBlock = brokenBlock;
    }
    
    @Override
    public boolean checkMatch(@NotNull Player player, @NotNull ConfigurationSection requirement) {
        if (brokenBlock == null) {
            return false;
        }
        
        String brokenBlockName = brokenBlock.name();
        
        // Check for exact material match
        String material = requirement.getString("material");
        if (material != null) {
            return brokenBlockName.equalsIgnoreCase(material);
        }
        
        // Check for list of materials
        List<String> materials = requirement.getStringList("materials");
        if (!materials.isEmpty()) {
            return materials.stream().anyMatch(mat -> brokenBlockName.equalsIgnoreCase(mat));
        }
        
        // Check for regex pattern
        String regex = requirement.getString("regex");
        if (regex != null) {
            try {
                Pattern pattern = Pattern.compile(regex);
                return pattern.matcher(brokenBlockName).matches();
            } catch (PatternSyntaxException e) {
                return false;
            }
        }
        
        return false;
    }
}
