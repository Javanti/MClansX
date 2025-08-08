package com.github.javanti.mClansX.commands.impl;

import com.github.javanti.mClansX.commands.SubCommand;
import com.github.javanti.mClansX.config.Lang;
import com.github.javanti.mClansX.entity.Clan;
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
public class JoinSubCommand implements SubCommand {
    private final @NotNull ClanManager clanManager;
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        if(args.length == 2) {
            return clanManager.getClans().stream().map(Clan::getName).toList();
        }
        return List.of();
    }

    @Override
    public List<String> getSubCommand() {
        return List.of("join");
    }

    @Override
    public void execute(@NonNull CommandSender sender, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Lang.getString("cmd.only_players"));
            return;
        }
        if (!sender.hasPermission("mClans.admin")) {
            sender.sendMessage(Lang.getString("cmd.no_permissions"));
            return;
        }
        ClanPlayer clanPlayer = clanManager.getClanPlayer(sender.getName());
        if(clanPlayer != null){
            sender.sendMessage(Lang.getString("cmd.join.already"));
            return;
        }
        if (args.length <= 1) {
            sender.sendMessage(Lang.getString("cmd.join.name_needed"));
            return;
        }
        Clan clan = clanManager.getClanByName(args[1]);
        if (clan == null) {
            sender.sendMessage(Lang.getString("cmd.join.name_invalid"));
            return;
        }
        clanManager.joinToClan(clan,player);
        clan.broadcast(MessageFormat.format(Lang.getString("cmd.join.success"), sender.getName()));
    }
}
