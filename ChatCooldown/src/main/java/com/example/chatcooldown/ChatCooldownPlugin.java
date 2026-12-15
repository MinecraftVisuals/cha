package com.example.chatcooldown;

import org.bukkit.plugin.java.JavaPlugin;

public final class ChatCooldownPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(new ChatListener(), this);
        getLogger().info("ChatCooldown enabled.");
    }

    @Override
    public void onDisable() {
        getLogger().info("ChatCooldown disabled.");
    }
}
