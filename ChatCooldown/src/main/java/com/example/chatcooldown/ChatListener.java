package com.example.chatcooldown;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ChatListener implements Listener {

    private static final long COOLDOWN_MS = 3000L;

    // Chat is async, so use a thread-safe map
    private final Map<UUID, Long> lastChat = new ConcurrentHashMap<>();

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncChatEvent event) {
        Player player = event.getPlayer();

        if (player.hasPermission("chatcooldown.bypass")) {
            return;
        }

        long now = System.currentTimeMillis();
        Long last = lastChat.get(player.getUniqueId());

        if (last != null) {
            long elapsed = now - last;
            if (elapsed < COOLDOWN_MS) {
                double remaining = (COOLDOWN_MS - elapsed) / 1000.0;

                event.setCancelled(true);
                player.sendMessage(
                    Component.text(
                        String.format(Locale.US, "Please wait %.1fs before chatting again.", remaining),
                        NamedTextColor.RED,
                        TextDecoration.BOLD
                    )
                );
                return;
            }
        }

        // Only start the cooldown when a message actually goes through
        lastChat.put(player.getUniqueId(), now);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        lastChat.remove(event.getPlayer().getUniqueId());
    }
}
