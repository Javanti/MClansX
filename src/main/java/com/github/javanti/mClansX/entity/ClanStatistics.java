package com.github.javanti.mClansX.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Getter
@Setter
@Entity
@Table(name = "clan_statistics")
@NoArgsConstructor
public class ClanStatistics {
   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Long id;

   public Long clanCreated = System.currentTimeMillis();
   public Double maxBalance = 0.0;
   public Integer maxPlayers = 1;
   public Integer blockPlace = 0;
   public Integer blockBreak = 0;
   public Integer killPlayer = 0;
   public Integer killMob = 0;
   public Integer killSpawnerMob = 0;
   public Integer deathByPlayer = 0;
   public Integer deathByMob = 0;

   public double getPoints() {
      double points = (double)(this.maxPlayers * 5) + (double)this.blockBreak * 5.0E-4D +
              (double)this.blockPlace * 5.0E-4D + (double)this.killPlayer * 0.25D +
              (double)this.killSpawnerMob * 0.001D + (double)this.killMob * 0.1D -
              (double)this.deathByMob * 0.1D - (double)this.deathByPlayer * 0.25D;
      return Math.max(points, 0.0D);
   }
}
