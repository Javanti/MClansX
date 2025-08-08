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
public class PaySubCommand implements SubCommand {
    private final @NotNull ClanManager clanManager;
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        if(args.length == 1) {
            return List.of("<сумма>");
        }
        return List.of();
    }

    @Override
    public List<String> getSubCommand() {
        return List.of("pay","deposit");
    }

    @Override
    public void execute(@NonNull CommandSender sender, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Lang.getString("cmd.only_players"));
            return;
        }
        ClanPlayer clanPlayer = clanManager.getClanPlayer(sender.getName());
        if (clanPlayer == null) {
            sender.sendMessage(Lang.getString("cmd.pay.no_clan"));
            return;
        }
        ClanPlayer cp =clanManager.getMember(player.getName(), clanPlayer.getClan());
        if (!cp.getRank().hasPermission(ClanPermission.BALANCE_DEPOSIT)) {
            sender.sendMessage(Lang.getString("cmd.pay.no_permission"));
            return;
        }
        if (args.length <= 1) {
            sender.sendMessage(Lang.getString("cmd.pay.amount_needed"));
            return;
        }
        if (!NumberUtils.isDigits(args[1])) {
            sender.sendMessage(Lang.getString("cmd.pay.amount_invalid"));
            return;
        }
        double amount = Double.parseDouble(args[1]);
        if (amount < 0.0D) {
            sender.sendMessage(Lang.getString("cmd.pay.amount_invalid"));
            return;
        }
        if (MClansX.economy == null) {
            sender.sendMessage(Lang.getString("cmd.pay.economy_fail"));
            return;
        }
        if (!MClansX.economy.has(player, amount)) {
            sender.sendMessage(Lang.getString("cmd.pay.no_money"));
            return;
        }
        MClansX.economy.withdrawPlayer(player, amount);
        Clan clan = clanPlayer.getClan();
        clan.setBalance(clan.getBalance() - amount);
        clan.getStats().maxBalance = clan.getBalance();
        clanManager.saveClan(clan);
        clan.broadcast(MessageFormat.format(Lang.getString("cmd.pay.success"), player.getName(), amount));
    }
}
