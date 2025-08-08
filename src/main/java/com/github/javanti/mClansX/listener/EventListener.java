/* Decompiler 21ms, total 795ms, lines 54 */
package com.github.javanti.mClansX.listener;

import com.github.javanti.mClansX.entity.Clan;
import com.github.javanti.mClansX.entity.ClanPlayer;
import com.github.javanti.mClansX.manager.ClanManager;
import com.github.javanti.mClansX.config.Lang;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;

@RequiredArgsConstructor
public class EventListener implements Listener {
   private final ClanManager clanManager;

   @EventHandler
   public void PlayerJoinEvent(PlayerJoinEvent event) {
      Player player = event.getPlayer();
      ClanPlayer clanPlayer = clanManager.getClanPlayer(player.getName());
      if(clanPlayer != null){
         clanPlayer.getClan().sendWelcome(player);
      }
   }

   @EventHandler
   public void EntityDamageByEntityEvent(EntityDamageByEntityEvent event) {
      Entity eSource = event.getDamager();
      Entity eTarget = event.getEntity();

      if (eSource instanceof Projectile && ((Projectile) eSource).getShooter() instanceof Player) {
         eSource = (Entity) ((Projectile) eSource).getShooter();
      }

      if (eSource instanceof Player source && eTarget instanceof Player target) {
         ClanPlayer sourcePlayer = clanManager.getClanPlayer(source.getName());
         ClanPlayer targetPlayer = clanManager.getClanPlayer(target.getName());

         if(targetPlayer == null || sourcePlayer == null) return;

         Clan cSource = sourcePlayer.getClan();
         Clan cTarget = targetPlayer.getClan();

         if (cTarget.equals(cSource) && !cTarget.getPvp()) {
            event.setCancelled(true);
            target.sendMessage(Lang.getString("pvp.denied"));
         }
      }
   }

}
