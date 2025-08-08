package com.github.javanti.mClansX.commands.impl;

import com.github.javanti.mClansX.MClansX;
import com.github.javanti.mClansX.commands.SubCommand;
import com.github.javanti.mClansX.config.Lang;
import com.github.javanti.mClansX.entity.Clan;
import com.github.javanti.mClansX.entity.ClanPermission;
import com.github.javanti.mClansX.entity.ClanPlayer;
import com.github.javanti.mClansX.manager.ClanManager;
import com.github.javanti.mClansX.utils.ColorUtilities;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.text.MessageFormat;
import java.util.List;

@RequiredArgsConstructor
public class RenameSubCommand implements SubCommand {
    private final @NotNull ClanManager clanManager;
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        return List.of();
    }

    @Override
    public List<String> getSubCommand() {
        return List.of("rename","tag");
    }

    @Override
    public void execute(@NonNull CommandSender sender, @NotNull String label, @NotNull String[] args) {
        if(!(sender instanceof Player player)){
            sender.sendMessage(Lang.getString("cmd.only_players"));
            return;
        }
        ClanPlayer clanPlayer = clanManager.getClanPlayer(player.getName());
        if(clanPlayer == null){
            sender.sendMessage(Lang.getString("cmd.rename.no_clan"));
            return;
        }
        if(!clanPlayer.getRank().hasPermission(ClanPermission.RENAME)){
            sender.sendMessage(Lang.getString("cmd.rename.no_permission"));
            return;
        }
        if(args.length < 2){
            sender.sendMessage(Lang.getString("cmd.rename.name_needed"));
            return;
        }
        String newName = ColorUtilities.toColorText(args[1]);

        Clan clan = clanPlayer.getClan();
        String oldName = clan.getName();

        if(newName.equalsIgnoreCase(oldName)){
            sender.sendMessage(Lang.getString("cmd.rename.equals"));
            return;
        }
        if(clanManager.getClanByName(newName) != null){
            sender.sendMessage(Lang.getString("cmd.rename.exists"));
            return;
        }
        if(newName.length() > MClansX.config.getInt("settings.clans.sizes.clan.name.max")){
            sender.sendMessage(MessageFormat.format(Lang.getString("cmd.rename.name.too_long"),MClansX.config.getInt("settings.clans.sizes.clan.name.max")));
            return;
        }
        if(newName.length() < MClansX.config.getInt("settings.clans.sizes.clan.name.min")){
            sender.sendMessage(MessageFormat.format(Lang.getString("cmd.rename.name.too_short"),MClansX.config.getInt("settings.clans.sizes.clan.name.min")));
            return;
        }
        if(clan.balanceNotHas(MClansX.config.getDouble("settings.clans.costs.rename"))){
            sender.sendMessage(MessageFormat.format(Lang.getString("cmd.rename.no_money"), MClansX.config.getDouble("settings.clans.costs.rename") - clan.getBalance()));
            return;
        }
        String oldDisplayName = clan.getDisplayName();
        clan.balanceTake(MClansX.config.getDouble("settings.clans.costs.rename"));
        clan.setName(ColorUtilities.stripColor(newName));
        clan.setDisplayName(newName);
        clanManager.saveClan(clan);
        clan.broadcast(MessageFormat.format(Lang.getString("cmd.rename.success"), sender.getName(), oldDisplayName, newName));
    }
}
