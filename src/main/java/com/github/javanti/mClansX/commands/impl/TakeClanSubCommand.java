package com.github.javanti.mClansX.commands.impl;

import com.github.javanti.mClansX.MClansX;
import com.github.javanti.mClansX.commands.SubCommand;
import com.github.javanti.mClansX.config.Lang;
import com.github.javanti.mClansX.entity.Clan;
import com.github.javanti.mClansX.entity.ClanPermission;
import com.github.javanti.mClansX.entity.ClanPlayer;
import com.github.javanti.mClansX.manager.ClanManager;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.math.NumberUtils;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.text.MessageFormat;
import java.util.List;
@RequiredArgsConstructor
public class TakeClanSubCommand implements SubCommand {
    private final ClanManager clanManager;
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        if(args.length == 2) {
            return List.of("<сумма>");
        }
        return List.of();
    }

    @Override
    public List<String> getSubCommand() {
        return List.of("take","withdraw");
    }

    @Override
    public void execute(@NonNull CommandSender sender, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Lang.getString("cmd.only_players"));
            return;
        }
        ClanPlayer clanPlayer = clanManager.getClanPlayer(player.getName());
        if (clanPlayer == null) {
            player.sendMessage(Lang.getString("cmd.take.no_clan"));
            return;
        }
        if(!clanPlayer.getRank().hasPermission(ClanPermission.BALANCE_TAKE)){
            sender.sendMessage(Lang.getString("cmd.take.no_permission"));
            return;
        }
        if (args.length <= 1) {
            sender.sendMessage(Lang.getString("cmd.take.amount_needed"));
            return;
        }
        if (!NumberUtils.isDigits(args[1])) {
            sender.sendMessage(Lang.getString("cmd.take.amount_invalid"));
            return;
        }
        double amount = Double.parseDouble(args[1]);
        if (amount < 0.0D) {
            sender.sendMessage(Lang.getString("cmd.take.amount_invalid"));
            return;
        }
        if (MClansX.economy == null) {
            sender.sendMessage(Lang.getString("cmd.take.economy_fail"));
            return;
        }
        if (clanPlayer.getClan().balanceNotHas(amount)) {
            sender.sendMessage(Lang.getString("cmd.take.no_money"));
        }
        Clan clan = clanPlayer.getClan();
        MClansX.economy.depositPlayer(player, amount);
        clan.balanceTake(amount);
        clanManager.saveClan(clan);
        clan.broadcast(MessageFormat.format(Lang.getString("cmd.take.success"), player.getName(), amount));
    }
}
