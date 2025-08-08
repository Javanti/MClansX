package com.github.javanti.mClansX.commands.impl;

import com.github.javanti.mClansX.commands.SubCommand;
import com.github.javanti.mClansX.config.Lang;
import com.github.javanti.mClansX.entity.Clan;
import com.github.javanti.mClansX.entity.ClanPermission;
import com.github.javanti.mClansX.entity.ClanPlayer;
import com.github.javanti.mClansX.manager.ClanManager;
import com.github.javanti.mClansX.utils.ColorUtilities;
import com.google.common.base.Joiner;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.text.MessageFormat;
import java.util.Arrays;
import java.util.List;

@RequiredArgsConstructor
public class WelcomeSubCommand implements SubCommand {
    private final @NotNull ClanManager clanManager;
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        return List.of();
    }

    @Override
    public List<String> getSubCommand() {
        return List.of("welcome");
    }

    @Override
    public void execute(@NonNull CommandSender sender, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(Lang.getString("cmd.only_players"));
            return;
        }
        ClanPlayer clanPlayer = clanManager.getClanPlayer(sender.getName());
        if (clanPlayer == null) {
            sender.sendMessage(Lang.getString("cmd.welcome.no_clan"));
            return;
        }
        if (!clanPlayer.getRank().hasPermission(ClanPermission.WELCOME)) {
            sender.sendMessage(Lang.getString("cmd.welcome.no_permission"));
            return;
        }
        if (args.length <= 1) {
            sender.sendMessage(Lang.getString("cmd.welcome.welcome_needed"));
            return;
        }
        Clan clan = clanPlayer.getClan();
        String welcome = Joiner.on(" ").join(Arrays.copyOfRange(args, 1, args.length));
        welcome = ColorUtilities.toColorText(welcome);

        clan.setWelcome(welcome);
        clanManager.saveClan(clan);
        clan.broadcast(MessageFormat.format(Lang.getString("cmd.welcome.success"), sender.getName(), welcome));
    }
}
