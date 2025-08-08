package com.github.javanti.mClansX.listener;

import com.github.javanti.mClansX.MClansX;
import com.github.javanti.mClansX.config.Lang;
import com.github.javanti.mClansX.entity.ClanPlayer;
import com.github.javanti.mClansX.manager.ClanManager;
import com.github.javanti.mClansX.utils.Cooldown;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import org.bukkit.event.entity.SpawnerSpawnEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.java.JavaPlugin;

@RequiredArgsConstructor
public class StatsListener implements Listener {
   private final @NotNull ClanManager clanManager;
   private final @NotNull JavaPlugin plugin;
   private final Cooldown cooldown = new Cooldown();

   @EventHandler
   public void onBlockBreak(BlockBreakEvent event) {
      clanManager.updateStats(event.getPlayer().getName(), clan -> ++clan.getStats().blockBreak);
   }

   @EventHandler
   public void onBlockPlace(BlockPlaceEvent event) {
      clanManager.updateStats(event.getPlayer().getName(), clan -> ++clan.getStats().blockPlace);
   }

   @EventHandler
   public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
      if (!(event.getEntity() instanceof LivingEntity victim)) return;
      Entity attacker = event.getDamager();

      if (victim.getHealth() - event.getFinalDamage() > 0.0) return;

      if (attacker instanceof Projectile projectile && projectile.getShooter() instanceof Player) {
         attacker = (Entity) projectile.getShooter();
      }

      if (attacker instanceof Player playerAttacker && victim instanceof Player playerVictim) {
         handlePlayerVsPlayer(playerAttacker, playerVictim);
      } else if (attacker instanceof Monster && victim instanceof Player playerVictim) {
         handleMobVsPlayer(playerVictim);
      } else if (attacker instanceof Player playerAttacker && victim instanceof Monster monsterVictim) {
         handlePlayerVsMob(playerAttacker, monsterVictim);
      }
   }

   @EventHandler
   public void onSpawnerSpawn(SpawnerSpawnEvent event) {
      event.getEntity().setMetadata("spawnedBySpawner", new FixedMetadataValue(plugin, true));
   }



   private void handlePlayerVsPlayer(Player eSource, Player eTarget) {
      if (hasCooldown(eSource, eTarget, Lang.getString("player.kill.cooldown"))) return;
      setCooldown(eSource, eTarget, MClansX.config.getInt("player.kill.cooldown"));

      ClanPlayer targetPlayer = clanManager.getClanPlayer(eTarget.getName());
      if (targetPlayer != null) {
         clanManager.updateStats(eTarget.getName(), clan -> ++clan.getStats().deathByPlayer);
      }

      ClanPlayer sourcePlayer = clanManager.getClanPlayer(eSource.getName());
      if (sourcePlayer != null) {
         clanManager.updateStats(eSource.getName(), clan -> ++clan.getStats().killPlayer);
      }
   }

   private void handleMobVsPlayer(Player eTarget) {
      ClanPlayer targetPlayer = clanManager.getClanPlayer(eTarget.getName());
      if (targetPlayer != null) {
         clanManager.updateStats(targetPlayer.getName(), clan -> ++clan.getStats().deathByMob);
      }
   }

   private void handlePlayerVsMob(Player eSource, Monster eTarget) {
      ClanPlayer sourcePlayer = clanManager.getClanPlayer(eSource.getName());
      if (sourcePlayer != null && !eTarget.hasMetadata("spawnedBySpawner")) {
         if(hasCooldown(eSource,eTarget, Lang.getString("mob.kill.cooldown"))) return;
         setCooldown(eSource, eTarget, MClansX.config.getInt("mob.kill.cooldown"));
         clanManager.updateStats(sourcePlayer.getName(), clan -> ++clan.getStats().killMob);
      }

      if (sourcePlayer != null && eTarget.hasMetadata("spawnedBySpawner")) {
         if(hasCooldown(eSource,eTarget, Lang.getString("spawned.mob.kill.cooldown"))) return;
         setCooldown(eSource, eTarget, MClansX.config.getInt("spawned.mob.kill.cooldown"));
         clanManager.updateStats(sourcePlayer.getName(), clan -> ++clan.getStats().killSpawnerMob);
      }
   }
   private boolean hasCooldown(LivingEntity attacker, LivingEntity victim, String message) {
      if(cooldown.isHasCooldown(attacker.getUniqueId()+"_kill_"+victim.getUniqueId())){
         attacker.sendMessage(message);
         return true;
      }
      return false;
   }

   private void setCooldown(LivingEntity attacker, LivingEntity victim, long time) {
      if(time <= 0) return;
      cooldown.setCooldown(attacker.getUniqueId()+"_kill_"+victim.getUniqueId(),time);
   }

}

