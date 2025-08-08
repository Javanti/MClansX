package com.github.javanti.mClansX.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Objects;


@Setter
@Getter
@Entity
@Table(name = "clan_players")
@NoArgsConstructor
public class ClanPlayer {

   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Long id;

   @NotEmpty
   @NotNull
   @Column(unique = true)
   private String name;

   @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
   @NotNull
   private Clan clan;

   @ManyToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
   @NotNull
   private ClanRank rank;

   public ClanPlayer(@NotNull @NotEmpty String name, @NotNull Clan clan, @NotNull ClanRank rank) {
      this.name = name;
      this.clan = clan;
      this.rank = rank;
   }

   public Player getPlayer() {
      return Bukkit.getPlayer(name);
   }

   public boolean isLeader() {
      return clan.getOwner().getName().equalsIgnoreCase(name);
   }

   @Override
   public boolean equals(Object o) {
      if (o == null || getClass() != o.getClass()) return false;
      ClanPlayer that = (ClanPlayer) o;
      return Objects.equals(name, that.name);
   }

   @Override
   public int hashCode() {
      return Objects.hashCode(name);
   }
}
