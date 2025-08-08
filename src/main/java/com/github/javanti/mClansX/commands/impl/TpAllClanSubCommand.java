package com.github.javanti.mClansX.commands.impl;

import com.github.javanti.mClansX.MClansX;
import com.github.javanti.mClansX.commands.SubCommand;
import com.github.javanti.mClansX.config.Lang;
import com.github.javanti.mClansX.entity.Clan;
import com.github.javanti.mClansX.entity.ClanPermission;
import com.github.javanti.mClansX.entity.ClanPlayer;
import com.github.javanti.mClansX.manager.ClanManager;
import com.github.javanti.mClansX.utils.Cooldown;
import com.github.javanti.mClansX.utils.Utils;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.text.MessageFormat;
import java.util.List;
import java.util.Objects;

@RequiredArgsConstructor
public class TpAllClanSubCommand implements SubCommand {
    private final @NotNull ClanManager clanManager;
    private final @NotNull Cooldown cooldown;

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        return List.of();
    }

    @Override
    public List<String> getSubCommand() {
        return List.of("tpall");
    }

    @Override
    public void execute(@NotNull CommandSender sender, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Lang.getString("cmd.only_players"));
            return;
        }

        ClanPlayer clanPlayer = clanManager.getClanPlayer(player.getName());
        if (clanPlayer == null) {
            sender.sendMessage(Lang.getString("cmd.tpall.no_clan"));
            return;
        }
        if(!clanPlayer.getRank().hasPermission(ClanPermission.TPALL)){
            sender.sendMessage(Lang.getString("cmd.tpall.no_permission"));
            return;
        }
        Clan clan = clanPlayer.getClan();
        Bukkit.getScheduler().runTaskAsynchronously(MClansX.plugin, () -> {
            List<Player> onlineMembers = clan.getMembers().stream()
                    .map(ClanPlayer::getPlayer)
                    .filter(Objects::nonNull)
                    .filter(member -> !member.getUniqueId().equals(player.getUniqueId()))
                    .toList();

            if (onlineMembers.isEmpty()) {
                sender.sendMessage(Lang.getString("cmd.tpall.no_online"));
                return;
            }

            String key = player.getName() + "_" + "clan_tpall";
            if(cooldown.isHasCooldown(key)){
                sender.sendMessage(MessageFormat.format(Lang.getString("cmd.tpall.cooldown"), Utils.getTimeLeft(cooldown.getCooldown(key))));
                return;
            }
            cooldown.setCooldown(key, MClansX.config.getLong("settings.clans.cooldowns.tpall"));

            onlineMembers.forEach(member -> Bukkit.getScheduler().callSyncMethod(MClansX.plugin, () -> member.teleport(player)));
            clan.broadcast(Lang.getString("cmd.tpall.success"));
        });
    }
}
