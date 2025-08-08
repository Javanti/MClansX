package com.github.javanti.mClansX.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.Objects;

@Entity
@NoArgsConstructor
@Getter
@Setter
@Table(name = "clan_homes")
public class ClanHome {

   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Long id;

   @NotNull
   private String world;
   @NotNull
   private Double x;
   @NotNull
   private Double y;
   @NotNull
   private Double z;
   @NotNull
   private Float yaw;
   @NotNull
   private Float pitch;

   public ClanHome(@NotNull Location loc) {
      this.world = Objects.requireNonNull(loc.getWorld()).getName();
      this.x = loc.getX();
      this.y = loc.getY();
      this.z = loc.getZ();
      this.yaw = loc.getYaw();
      this.pitch = loc.getPitch();
   }

   public World getWorld() {
      return Bukkit.getWorld(this.world);
   }

   public Location getLocation() {
      return new Location(this.getWorld(), this.x, this.y, this.z, this.yaw, this.pitch);
   }
}
