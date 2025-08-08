package com.github.javanti.mClansX.entity;


import com.github.javanti.mClansX.config.Lang;
import lombok.Getter;

import java.util.Locale;

@Getter
public enum ClanPermission {
   RANK_MANAGE(Lang.getString("permissions.rank_manage")),
   RANK_SET(Lang.getString("permissions.rank_set")),
   HOME_SET(Lang.getString("permissions.home_set")),
   HOME_TP(Lang.getString("permissions.home_tp")),
   BALANCE_TAKE(Lang.getString("permissions.balance_take")),
   BALANCE_DEPOSIT(Lang.getString("permissions.balance_deposit")),
   KICK(Lang.getString("permissions.kick")),
   INVITE(Lang.getString("permissions.invite")),
   CHAT(Lang.getString("permissions.chat")),
   PVP(Lang.getString("permissions.pvp")),
   DELETE(Lang.getString("permissions.delete")),
   LEADER(Lang.getString("permissions.leader")),
   TPALL(Lang.getString("permissions.tpall")),
   WELCOME(Lang.getString("permissions.welcome")),
   RENAME(Lang.getString("permissions.rename")),
   ALL(Lang.getString("permissions.all")),
   CHEST(Lang.getString("permissions.chest"));

   private final String description;

   ClanPermission(String description) {
      this.description = description;
   }

   public static ClanPermission getByName(String name) {
     try {
        return valueOf(name.toUpperCase(Locale.ENGLISH));
     }catch (IllegalArgumentException e){
        return null;
     }
   }
}
