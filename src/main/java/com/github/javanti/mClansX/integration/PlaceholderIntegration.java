package com.github.javanti.mClansX.integration;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public final class PlaceholderIntegration {
    private static final boolean enabled = check();

    private static boolean check(){
        Plugin plugin = Bukkit.getPluginManager().getPlugin("PlaceholderAPI");
        return plugin != null && plugin.isEnabled();
    }

    public static String setPlaceholders(Player player, String message) {
        if(enabled) return PlaceholderAPI.setPlaceholders(player, message);
        return message;
    }
}
