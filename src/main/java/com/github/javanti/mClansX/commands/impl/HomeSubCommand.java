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
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.text.MessageFormat;
import java.util.List;
@RequiredArgsConstructor
public class HomeSubCommand implements SubCommand {
    private final @NotNull ClanManager clanManager;
    private final @NotNull Cooldown cooldown;
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        return List.of();
    }

    @Override
    public List<String> getSubCommand() {
        return List.of("home");
    }

    @Override
    public void execute(@NonNull CommandSender sender, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Lang.getString("cmd.only_players"));
            return;
        }

        ClanPlayer clanPlayer = clanManager.getClanPlayer(sender.getName());

        if(clanPlayer == null) {
            sender.sendMessage(Lang.getString("cmd.home.no_clan"));
            return;
        }
        if(!clanPlayer.getRank().hasPermission(ClanPermission.HOME_TP)) {
            sender.sendMessage(Lang.getString("cmd.home.no_permission"));
            return;
        }
        Clan clan = clanPlayer.getClan();
        if (clan.getHome() == null) {
            sender.sendMessage(Lang.getString("cmd.home.no_home"));
            return;
        }
        String key = player.getName() + "_" + "clan_home";
        if (cooldown.isHasCooldown(key)) {
            sender.sendMessage(MessageFormat.format(Lang.getString("cmd.home.cooldown"), Utils.getTimeLeft(cooldown.getCooldown(key))));
            return;
        }
        cooldown.setCooldown(key, MClansX.config.getLong("settings.clans.cooldowns.home"));
        sender.sendMessage(player.teleport(clan.getHome().getLocation()) ? Lang.getString("cmd.home.success") : Lang.getString("cmd.home.denied"));
    }
}
