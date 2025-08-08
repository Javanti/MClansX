package com.github.javanti.mClansX.commands.impl;

import com.github.javanti.mClansX.commands.SubCommand;
import com.github.javanti.mClansX.config.Lang;
import com.github.javanti.mClansX.entity.Clan;
import com.github.javanti.mClansX.entity.ClanPlayer;
import com.github.javanti.mClansX.manager.ClanManager;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.text.MessageFormat;
import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class InfoSubCommand implements SubCommand {
    private final @NotNull ClanManager clanManager;
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        return List.of();
    }

    @Override
    public List<String> getSubCommand() {
        return List.of("info");
    }

    @Override
    public void execute(@NonNull CommandSender sender, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Lang.getString("cmd.only_players"));
            return;
        }
        ClanPlayer clanPlayer = clanManager.getClanPlayer(sender.getName());
        if (clanPlayer == null) {
            player.sendMessage(Lang.getString("cmd.stats.no_clan"));
            return;
        }
        Clan clan = clanPlayer.getClan();
        ClanPlayer leader = clan.getOwner();
        sender.sendMessage(MessageFormat.format(Lang.getString("cmd.info.title"), clan.getDisplayName()));
        sender.sendMessage(MessageFormat.format(Lang.getString("cmd.info.leader"), leader.getName()));
        sender.sendMessage(MessageFormat.format(Lang.getString("cmd.info.welcome"), (clan.getWelcome() == null) ? Lang.getString("cmd.info.welcome.none") : clan.getWelcome()));
        sender.sendMessage(MessageFormat.format(Lang.getString("cmd.info.balance"), clan.getBalance()));
        sender.sendMessage(MessageFormat.format(Lang.getString("cmd.info.home"), (clan.getHome() == null) ? Lang.getString("cmd.info.home.no") : Lang.getString("cmd.info.home.yes")));
        sender.sendMessage(MessageFormat.format(Lang.getString("cmd.info.pvp"), clan.getPvp() ? Lang.getString("cmd.info.pvp.on") : Lang.getString("cmd.info.pvp.off")));
        String membersList = clan.getMembers().stream()
                .map(x -> ChatColor.YELLOW + x.getName())
                .collect(Collectors.joining(ChatColor.WHITE + ", " + ChatColor.YELLOW));

        String message = String.format(Lang.getString("cmd.info.players"), clan.getMembers().size(), membersList);
        sender.sendMessage(message);
    }
}
