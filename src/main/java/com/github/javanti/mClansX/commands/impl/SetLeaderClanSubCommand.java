package com.github.javanti.mClansX.commands.impl;

import com.github.javanti.mClansX.commands.SubCommand;
import com.github.javanti.mClansX.config.Lang;
import com.github.javanti.mClansX.entity.Clan;
import com.github.javanti.mClansX.entity.ClanPermission;
import com.github.javanti.mClansX.entity.ClanPlayer;
import com.github.javanti.mClansX.manager.ClanManager;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.text.MessageFormat;
import java.util.List;
@RequiredArgsConstructor
public class SetLeaderClanSubCommand implements SubCommand {
    private final @NotNull ClanManager clanManager;
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        if(args.length == 2) {
            return null;
        }
        return List.of();
    }

    @Override
    public List<String> getSubCommand() {
        return List.of("leader","setLeader");
    }

    @Override
    public void execute(@NonNull CommandSender sender, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Lang.getString("cmd.only_players"));
            return;
        }
        ClanPlayer clanPlayer = clanManager.getClanPlayer(player.getName());
        if (clanPlayer == null) {
            player.sendMessage(Lang.getString("cmd.leader.no_clan"));
            return;
        }
        if(!clanPlayer.getRank().hasPermission(ClanPermission.LEADER)){
            sender.sendMessage(Lang.getString("cmd.leader.no_permission"));
            return;
        }
        if (args.length == 1) {
            sender.sendMessage(Lang.getString("cmd.leader.name_needed"));
            return;
        }
        ClanPlayer newLeader = clanManager.getMember(args[1],clanPlayer.getClan());
        if (newLeader == null) {
            sender.sendMessage(Lang.getString("cmd.leader.out_clan"));
            return;
        }
        Clan clan = clanPlayer.getClan();
        ClanPlayer oldLeader = clan.getOwner();
        clanManager.setRank("leader", newLeader);
        clanManager.setRank("player", oldLeader);
        clanPlayer.getClan().broadcast(MessageFormat.format(Lang.getString("cmd.leader.success"), sender.getName(), newLeader.getName()));
    }
}
