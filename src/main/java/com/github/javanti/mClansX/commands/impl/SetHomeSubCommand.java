package com.github.javanti.mClansX.commands.impl;

import com.github.javanti.mClansX.commands.SubCommand;
import com.github.javanti.mClansX.config.Lang;
import com.github.javanti.mClansX.entity.Clan;
import com.github.javanti.mClansX.entity.ClanHome;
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
public class SetHomeSubCommand implements SubCommand {
    private final @NotNull ClanManager clanManager;
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        return List.of();
    }

    @Override
    public List<String> getSubCommand() {
        return List.of("sethome");
    }

    @Override
    public void execute(@NonNull CommandSender sender, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Lang.getString("cmd.only_players"));
            return;
        }
        ClanPlayer clanPlayer = clanManager.getClanPlayer(sender.getName());
        if (clanPlayer == null) {
            sender.sendMessage(Lang.getString("cmd.sethome.no_clan"));
            return;
        }
        if(!clanPlayer.getRank().hasPermission(ClanPermission.HOME_SET)) {
            sender.sendMessage(Lang.getString("cmd.sethome.no_permission"));
            return;
        }
        Clan clan = clanPlayer.getClan();
        boolean near = (clan.getHome() != null && clan.getHome().getLocation().getWorld() == player.getWorld() && clan.getHome().getLocation().distance(player.getLocation()) < 5.0D);
        if ((args.length > 1 && (args[1].equalsIgnoreCase("none") || args[1].equalsIgnoreCase("null"))) || near) {
            clan.setHome(null);
            clanManager.saveClan(clan);
            clan.broadcast(MessageFormat.format(Lang.getString("cmd.sethome.removed"), player.getName()));
        } else {
            clan.setHome(new ClanHome(player.getLocation()));
            clanManager.saveClan(clan);
            clan.broadcast(MessageFormat.format(Lang.getString("cmd.sethome.success"), player.getName()));
        }
    }
}
