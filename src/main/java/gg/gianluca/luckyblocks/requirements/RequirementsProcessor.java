package gg.gianluca.luckyblocks.requirements;

import org.bukkit.entity.Player;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;

public interface RequirementsProcessor {
    boolean checkMatch(@NotNull Player player, @NotNull ConfigurationSection requirement);
}
