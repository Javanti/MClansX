package com.github.javanti.mClansX.commands.impl;

import com.github.javanti.mClansX.commands.SubCommand;
import com.github.javanti.mClansX.config.Lang;
import com.github.javanti.mClansX.entity.Clan;
import com.github.javanti.mClansX.entity.ClanPermission;
import com.github.javanti.mClansX.entity.ClanPlayer;
import com.github.javanti.mClansX.entity.ClanRank;
import com.github.javanti.mClansX.manager.ClanManager;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.text.MessageFormat;
import java.util.Collections;
import java.util.List;
@RequiredArgsConstructor
public class SetRankSubCommand implements SubCommand {
    private final @NotNull ClanManager clanManager;
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        ClanPlayer clanPlayer = clanManager.getClanPlayer(sender.getName());
        if(clanPlayer == null) return Collections.emptyList();

        if(args.length == 2) {
            return null;
        }
        if(args.length == 3) {
            return clanPlayer.getClan().getRanks().stream().map(ClanRank::getName).toList();
        }
        return Collections.emptyList();
    }

    @Override
    public List<String> getSubCommand() {
        return List.of("setrank");
    }

    @Override
    public void execute(@NonNull CommandSender sender, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(Lang.getString("cmd.only_players"));
            return;
        }
        ClanPlayer clanPlayer = clanManager.getClanPlayer(sender.getName());
        if (clanPlayer == null) {
            sender.sendMessage(Lang.getString("cmd.setrank.no_clan"));
            return;
        }
        if(!clanPlayer.getRank().hasPermission(ClanPermission.RANK_SET)) {
            sender.sendMessage(Lang.getString("cmd.setrank.no_permission"));
            return;
        }
        if (args.length <= 1) {
            sender.sendMessage(Lang.getString("cmd.setrank.name_needed"));
            return;
        }
        Clan clan = clanPlayer.getClan();
        ClanPlayer player = clanManager.getMember(args[1],clan);
        if (player == null) {
            sender.sendMessage(Lang.getString("cmd.setrank.out_clan"));
            return;
        }
        if (player.getRank().getName().equalsIgnoreCase("Leader")) {
            sender.sendMessage(Lang.getString("cmd.setrank.leader"));
            return;
        }
        if (args.length == 2) {
            sender.sendMessage(Lang.getString("cmd.setrank.rank_needed"));
            return;
        }
        ClanRank rank = clanManager.getRank(args[2],clan);
        if (rank == null) {
            sender.sendMessage(Lang.getString("cmd.setrank.no_rank"));
            return;
        }
        if (rank.getName().equalsIgnoreCase("Leader")) {
            sender.sendMessage(Lang.getString("cmd.setrank.no_leader"));
            return;
        }
        player.setRank(rank);
        clanManager.updatePlayer(player);
        clan.broadcast(MessageFormat.format(Lang.getString("cmd.setrank.success"), sender.getName(), player.getName(), rank.getDisplayName()));
    }
}
