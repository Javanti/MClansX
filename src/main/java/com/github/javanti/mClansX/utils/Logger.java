package com.github.javanti.mClansX.utils;

import com.github.javanti.mClansX.MClansX;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.ConsoleCommandSender;


public final class Logger {
   private static final ConsoleCommandSender CONSOLE = Bukkit.getConsoleSender();
   public static void info(Object text) {
      CONSOLE.sendMessage(ChatColor.GREEN + "[" + MClansX.plugin.getName() + "] " + text);
   }
}