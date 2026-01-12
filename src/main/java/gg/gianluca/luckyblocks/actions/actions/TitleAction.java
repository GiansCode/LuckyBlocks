package gg.gianluca.luckyblocks.actions.actions;

import gg.gianluca.luckyblocks.actions.Action;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.title.Title;
import org.bukkit.entity.Player;

import java.time.Duration;

public class TitleAction implements Action {
    
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    
    public static void execute(Player player, String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        Component titleComponent = MINI_MESSAGE.deserialize(title);
        Component subtitleComponent = MINI_MESSAGE.deserialize(subtitle);
        
        Title.Times times = Title.Times.times(
            Duration.ofMillis(fadeIn * 50L),
            Duration.ofMillis(stay * 50L),
            Duration.ofMillis(fadeOut * 50L)
        );
        
        player.showTitle(Title.title(titleComponent, subtitleComponent, times));
    }
}
