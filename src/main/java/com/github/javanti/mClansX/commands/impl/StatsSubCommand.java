package com.github.javanti.mClansX.commands.impl;

import com.github.javanti.mClansX.commands.SubCommand;
import com.github.javanti.mClansX.config.Lang;
import com.github.javanti.mClansX.entity.Clan;
import com.github.javanti.mClansX.entity.ClanPlayer;
import com.github.javanti.mClansX.manager.ClanManager;
import com.github.javanti.mClansX.utils.Utils;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.text.MessageFormat;
import java.util.List;
@RequiredArgsConstructor
public class StatsSubCommand implements SubCommand {
    private final @NotNull ClanManager clanManager;
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        return List.of();
    }

    @Override
    public List<String> getSubCommand() {
        return List.of("stats");
    }

    @Override
    public void execute(@NonNull CommandSender sender, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Lang.getString("cmd.only_players"));
            return;
        }
        ClanPlayer clanPlayer = clanManager.getClanPlayer(player.getName());
        if (clanPlayer == null) {
            sender.sendMessage(Lang.getString("cmd.stats.no_clan"));
            return;
        }

        Clan clan = clanPlayer.getClan();
        player.sendMessage(MessageFormat.format(Lang.getString("cmd.stats.title"), clan.getDisplayName()));
        player.sendMessage(MessageFormat.format(Lang.getString("cmd.stats.rating"), clan.getStats().getPoints()));
        player.sendMessage(MessageFormat.format(Lang.getString("cmd.stats.created"), Utils.getTimeLeft(System.currentTimeMillis() - (clan.getStats()).clanCreated)));
        player.sendMessage(MessageFormat.format(Lang.getString("cmd.stats.player_kills"), (clan.getStats()).killPlayer));
        player.sendMessage(MessageFormat.format(Lang.getString("cmd.stats.mob_kills"), (clan.getStats()).killMob, (clan.getStats()).killSpawnerMob));
        player.sendMessage(MessageFormat.format(Lang.getString("cmd.stats.max_balance"), clan.getStats().maxBalance));
        player.sendMessage(MessageFormat.format(Lang.getString("cmd.stats.max_players"), (clan.getStats()).maxPlayers));
        player.sendMessage(MessageFormat.format(Lang.getString("cmd.stats.player_deaths"), (clan.getStats()).deathByPlayer));
        player.sendMessage(MessageFormat.format(Lang.getString("cmd.stats.mob_deaths"), (clan.getStats()).deathByMob));
        player.sendMessage(MessageFormat.format(Lang.getString("cmd.stats.block_break"), (clan.getStats()).blockBreak));
        player.sendMessage(MessageFormat.format(Lang.getString("cmd.stats.block_place"), (clan.getStats()).blockPlace));
    }
}
