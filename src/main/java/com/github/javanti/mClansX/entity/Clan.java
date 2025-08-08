package com.github.javanti.mClansX.entity;

import com.github.javanti.mClansX.config.Lang;
import com.github.javanti.mClansX.integration.PlaceholderIntegration;
import com.github.javanti.mClansX.utils.ColorUtilities;
import com.github.javanti.mClansX.utils.Utils;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;


import java.text.MessageFormat;
import java.util.*;

@Entity
@Table(name = "clans")
@Getter
@Setter
@NoArgsConstructor
public class Clan {

   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Long id;

   @Column(unique = true)
   @NotEmpty
   @NotNull
   private String name;

   @NotNull
   @NotEmpty
   private String displayName;

   @NotNull
   private Double balance;

   @NotNull
   private Boolean pvp;

   private String welcome;

   @OneToOne(cascade =  CascadeType.ALL)
   @JoinColumn(name = "leader_id")
   @NotNull
   private ClanPlayer owner;

   @OneToOne(cascade =  CascadeType.ALL)
   @JoinColumn(name = "home_id")
   private ClanHome home;

   @OneToOne(cascade =  CascadeType.ALL)
   @JoinColumn(name = "stats_id")
   private ClanStatistics stats;

   @ManyToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
   @JoinTable(
           name = "clan_rank_association",
           joinColumns = @JoinColumn(name = "clan_id"),
           inverseJoinColumns = @JoinColumn(name = "rank_id")
   )
   private Set<ClanRank> ranks = new HashSet<>();

   @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
   @JoinTable(
           name = "clan_player_association",
           joinColumns = @JoinColumn(name = "clan_id"),
           inverseJoinColumns = @JoinColumn(name = "player_id")
   )
   private Set<ClanPlayer> members = new HashSet<>();

   @ElementCollection(fetch = FetchType.EAGER)
   @CollectionTable(name = "clan_items", joinColumns = @JoinColumn(name = "clan_id"))
   @Column(name = "item_data",length = 1000)
   private List<String> itemData = new ArrayList<>();

   public Clan(@NotNull @NotEmpty String name, @NotEmpty String leaderName) {
      this.displayName = ColorUtilities.toColorText(name);
      this.name = ColorUtilities.stripColor(name);
      this.balance = 0.0;
      this.pvp = false;
      this.welcome = null;
      this.home = null;
      this.stats = new ClanStatistics();
      ClanRank leaderRank = createLeaderRank();
      ranks.add(createDefaultRank());
      ranks.add(leaderRank);
      this.owner = new ClanPlayer(leaderName,this,leaderRank);
      this.members.add(this.owner);
   }


   @Override
   public boolean equals(Object o) {
      if (o == null || getClass() != o.getClass()) return false;
      Clan clan = (Clan) o;
      return Objects.equals(name, clan.name);
   }

   @Override
   public int hashCode() {
      return Objects.hashCode(name);
   }

   public void broadcast(String message) {
      if(message == null) return;
      for (ClanPlayer member : getMembers()) {
         Player player = member.getPlayer();
         if(player != null){
            player.sendMessage(MessageFormat.format(Lang.getString("clan.broadcast"), this.displayName, message));
         }
      }
   }


   public void sendWelcome(Player player) {
      if (player != null && welcome != null) {
         Utils.sendActionBar(player, MessageFormat.format(PlaceholderIntegration.setPlaceholders(player, Lang.getString("clan.welcome.format")), this.displayName, this.welcome));
      }
   }

   public boolean balanceNotHas(double amount) {
      return !(this.balance >= amount);
   }

   public void balanceTake(double balance) {
     this.balance = Math.max(0, this.balance - balance);

   }

   private ClanRank createLeaderRank(){
      return new ClanRank(ChatColor.GRAY+"leader", Collections.singleton(ClanPermission.ALL),this);
   }

   private ClanRank createDefaultRank(){
      return new ClanRank(ChatColor.GOLD+"player", Set.of(ClanPermission.CHAT, ClanPermission.HOME_TP, ClanPermission.BALANCE_DEPOSIT, ClanPermission.CHEST),this);
   }
}
