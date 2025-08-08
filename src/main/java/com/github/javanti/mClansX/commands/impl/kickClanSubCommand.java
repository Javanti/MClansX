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
public class kickClanSubCommand implements SubCommand {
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
        return List.of("kick");
    }

    @Override
    public void execute(@NonNull CommandSender sender, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(Lang.getString("cmd.only_players"));
            return;
        }
        ClanPlayer clanPlayer = clanManager.getClanPlayer(sender.getName());
        if(clanPlayer == null){
            sender.sendMessage(Lang.getString("cmd.kick.no_clan"));
            return;
        }
        if(!clanPlayer.getRank().hasPermission(ClanPermission.KICK)){
            sender.sendMessage(Lang.getString("cmd.kick.no_permission"));
            return;
        }
        Clan clan = clanPlayer.getClan();

        if (args.length <= 1) {
            sender.sendMessage(Lang.getString("cmd.kick.name_needed"));
            return;
        }
        ClanPlayer kickcp = clanManager.getMember(args[1],clan);
        if (kickcp == null) {
            sender.sendMessage(Lang.getString("cmd.kick.out_clan"));
            return;
        }
        if(kickcp.getRank().getName().equalsIgnoreCase("leader")){
            sender.sendMessage(Lang.getString("cmd.kick.leader"));
            return;
        }
        clan.broadcast(MessageFormat.format(Lang.getString("cmd.kick.success"), sender.getName(), kickcp.getName()));
        clanManager.leaveClan(kickcp);
    }
}
