package com.github.javanti.mClansX.commands.impl;

import com.github.javanti.mClansX.commands.SubCommand;
import com.github.javanti.mClansX.config.Lang;
import com.github.javanti.mClansX.entity.ClanPermission;
import com.github.javanti.mClansX.entity.ClanPlayer;
import com.github.javanti.mClansX.manager.ClanManager;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

import java.text.MessageFormat;
import java.util.List;
@RequiredArgsConstructor
public class HelpSubCommand implements SubCommand {
    private final @NotNull ClanManager clanManager;
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        return List.of();
    }

    @Override
    public List<String> getSubCommand() {
        return List.of("help");
    }

    @Override
    public void execute(@NonNull CommandSender sender, @NotNull String label, @NotNull String[] args) {
        ClanPlayer cp = clanManager.getClanPlayer(sender.getName());
        if (cp == null) {
            sender.sendMessage(MessageFormat.format(Lang.getString("cmd.help.create"), label));
            return;
        }
        if (cp.getRank().hasPermission(ClanPermission.RENAME))
            sender.sendMessage(MessageFormat.format(Lang.getString("cmd.help.rename"), label));
        if (cp.getRank().hasPermission(ClanPermission.DELETE))
            sender.sendMessage(MessageFormat.format(Lang.getString("cmd.help.remove"), label));
        if (cp.getRank().hasPermission(ClanPermission.LEADER))
            sender.sendMessage(MessageFormat.format(Lang.getString("cmd.help.leader"), label));
        sender.sendMessage(MessageFormat.format(Lang.getString("cmd.help.info"), label));
        sender.sendMessage(MessageFormat.format(Lang.getString("cmd.help.stats"), label));
        if (cp.getRank().hasPermission(ClanPermission.WELCOME))
            sender.sendMessage(MessageFormat.format(Lang.getString("cmd.help.welcome"), label));
        if (cp.getRank().hasPermission(ClanPermission.BALANCE_DEPOSIT))
            sender.sendMessage(MessageFormat.format(Lang.getString("cmd.help.pay"), label));
        if (cp.getRank().hasPermission(ClanPermission.BALANCE_TAKE))
            sender.sendMessage(MessageFormat.format(Lang.getString("cmd.help.take"), label));
        if (cp.getRank().hasPermission(ClanPermission.PVP))
            sender.sendMessage(MessageFormat.format(Lang.getString("cmd.help.pvp"), label));
        if (cp.getRank().hasPermission(ClanPermission.INVITE))
            sender.sendMessage(MessageFormat.format(Lang.getString("cmd.help.invite"), label));
        if (cp.getRank().hasPermission(ClanPermission.KICK))
            sender.sendMessage(MessageFormat.format(Lang.getString("cmd.help.kick"), label));
        if (cp.getRank().hasPermission(ClanPermission.TPALL))
            sender.sendMessage(MessageFormat.format(Lang.getString("cmd.help.tpall"), label));
        if (cp.getRank().hasPermission(ClanPermission.RANK_MANAGE))
            sender.sendMessage(MessageFormat.format(Lang.getString("cmd.help.ranks"), label));
        if (cp.getRank().hasPermission(ClanPermission.RANK_SET))
            sender.sendMessage(MessageFormat.format(Lang.getString("cmd.help.setrank"), label));
        if(cp.getRank().hasPermission(ClanPermission.CHEST))
            sender.sendMessage(MessageFormat.format(Lang.getString("cmd.help.chest"), label));
        sender.sendMessage(MessageFormat.format(Lang.getString("cmd.help.leave"), label));
        sender.sendMessage(MessageFormat.format(Lang.getString("cmd.help.top"), label));
        if (sender.hasPermission("mClans.admin")) {
            sender.sendMessage(MessageFormat.format(Lang.getString("cmd.help.join"), label));
            sender.sendMessage(MessageFormat.format(Lang.getString("cmd.help.reload"), label));
        }
    }
}
