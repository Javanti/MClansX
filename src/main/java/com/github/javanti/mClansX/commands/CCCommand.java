/* Decompiler 5ms, total 235ms, lines 25 */
package com.github.javanti.mClansX.commands;

import com.github.javanti.mClansX.config.Lang;
import com.google.common.base.Joiner;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;


public class CCCommand implements CommandExecutor {
   @Override
   public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, String[] args) {
      if (!(sender instanceof Player player)) {
         sender.sendMessage(Lang.getString("cmd.only_players"));
      } else {
         String message = "%" + Joiner.on(" ").join(args);
         player.chat(message);
      }
      return true;
   }
}
