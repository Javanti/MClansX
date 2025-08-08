/* Decompiler 10ms, total 1023ms, lines 42 */
package com.github.javanti.mClansX.utils;

import java.util.concurrent.TimeUnit;

import net.md_5.bungee.api.ChatMessageType;
import org.bukkit.entity.Player;

public class Utils {
   public static void sendActionBar(Player player, String message) {
      player.spigot().sendMessage(ChatMessageType.ACTION_BAR,
              net.md_5.bungee.api.chat.TextComponent.fromLegacyText(ColorUtilities.toColorText(message)));
   }

   public static String getTimeLeft(long time) {
      if (time < 0L) {
         time = 0L;
      }

      String res;
      if (time < 60000L) {
         res = String.format("%d сек", TimeUnit.MILLISECONDS.toSeconds(time));
      } else if (time < 3600000L) {
         res = String.format("%d мин, %d сек", TimeUnit.MILLISECONDS.toMinutes(time), TimeUnit.MILLISECONDS.toSeconds(time) - TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(time)));
      } else if (time < 86400000L) {
         res = String.format("%d ч, %d мин, %d сек", TimeUnit.MILLISECONDS.toHours(time), TimeUnit.MILLISECONDS.toMinutes(time) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(time)), TimeUnit.MILLISECONDS.toSeconds(time) - TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(time)));
      } else {
         res = String.format("%d дн, %d ч, %d мин, %d сек", TimeUnit.MILLISECONDS.toDays(time), TimeUnit.MILLISECONDS.toHours(time) - TimeUnit.DAYS.toHours(TimeUnit.MILLISECONDS.toDays(time)), TimeUnit.MILLISECONDS.toMinutes(time) - TimeUnit.HOURS.toMinutes(TimeUnit.MILLISECONDS.toHours(time)), TimeUnit.MILLISECONDS.toSeconds(time) - TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(time)));
      }

      return res;
   }
}
