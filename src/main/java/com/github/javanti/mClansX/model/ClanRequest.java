package com.github.javanti.mClansX.model;

import com.github.javanti.mClansX.entity.Clan;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public record ClanRequest(@NotNull String name, @NotNull String targetName, @NotNull Clan clan, long createdAt) {

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ClanRequest that = (ClanRequest) o;
        return Objects.equals(clan, that.clan);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(clan);
    }
}
