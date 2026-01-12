package gg.gianluca.luckyblocks.requirements.processors;

import gg.gianluca.luckyblocks.requirements.RequirementsProcessor;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class MoneyProcessor implements RequirementsProcessor {
    
    private final Economy economy;
    
    public MoneyProcessor(Economy economy) {
        this.economy = economy;
    }
    
    @Override
    public boolean checkMatch(@NotNull Player player, @NotNull ConfigurationSection requirement) {
        if (economy == null) {
            return false;
        }
        
        double amount = requirement.getDouble("amount", 0.0);
        return economy.getBalance(player) >= amount;
    }
}
