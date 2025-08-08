package com.github.javanti.mClansX.entity;

import java.util.*;

import com.github.javanti.mClansX.utils.ColorUtilities;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.Setter;

@Setter
@Getter
@Entity
@NoArgsConstructor
public class ClanRank {
   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Long id;

   @NotEmpty
   @Column(unique = true)
   @NotNull
   private String name;

   @NotEmpty
   private String displayName;

   @ManyToMany(mappedBy = "ranks", cascade = CascadeType.ALL)
   private Set<Clan> clans = new HashSet<>();

   @ElementCollection(targetClass = ClanPermission.class, fetch = FetchType.EAGER)
   @CollectionTable(name = "clan_rank_permissions", joinColumns = @JoinColumn(name = "clan_rank_id"))
   @Enumerated(EnumType.STRING)
   private Set<ClanPermission> permissions = new HashSet<>();

   public ClanRank(@NonNull @NotEmpty String name,  @NotNull Set<ClanPermission> permissions, @NotNull Clan clan) {
      this.displayName = ColorUtilities.toColorText(name);
      this.name = ColorUtilities.stripColor(name);
      this.permissions = permissions;
      clans.add(clan);
   }

   public ClanRank(@NotNull @NotNull String name, @NotNull Clan clan){
      this.displayName = ColorUtilities.toColorText(name);
      this.name = ColorUtilities.stripColor(name);
      clans.add(clan);
   }

   public Set<ClanPermission> getPermissions() {
      return Collections.unmodifiableSet(this.permissions);
   }

   public void addPermission(@NotNull ClanPermission permission) {
      this.permissions.add(permission);
   }

   public void takePermission(@NotNull ClanPermission permission) {
      this.permissions.remove(permission);
   }

   public boolean hasPermission(@NotNull ClanPermission permission) {
      return this.permissions.contains(ClanPermission.ALL) || this.permissions.contains(permission);
   }

   @Override
   public boolean equals(Object o) {
      if (o == null || getClass() != o.getClass()) return false;
      ClanRank clanRank = (ClanRank) o;
      return Objects.equals(name, clanRank.name);
   }

   @Override
   public int hashCode() {
      return Objects.hashCode(name);
   }
}
