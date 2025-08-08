package com.github.javanti.mClansX.commands.impl;

import com.github.javanti.mClansX.MClansX;
import com.github.javanti.mClansX.commands.SubCommand;
import com.github.javanti.mClansX.config.Lang;
import com.github.javanti.mClansX.entity.Clan;
import com.github.javanti.mClansX.manager.ClanManager;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.text.MessageFormat;
import java.util.Collections;
import java.util.List;
@RequiredArgsConstructor
public class CreateClanSubCommand implements SubCommand {
    private final @NotNull ClanManager clanManager;
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        if(args.length == 2){
            return List.of("<имя>");
        }
        return Collections.emptyList();
    }

    @Override
    public List<String> getSubCommand() {
        return List.of("create","new");
    }


    @Override
    public void execute(@NonNull CommandSender sender, @NotNull String label, @NotNull String[] args) {
        if(!(sender instanceof Player player)){
            sender.sendMessage(Lang.getString("cmd.only_players"));
            return;
        }
        if (args.length < 2) {
            player.sendMessage(Lang.getString("cmd.create.name_needed"));
            return;
        }
        if(clanManager.getClanPlayer(player.getName()) != null){
            player.sendMessage(Lang.getString("cmd.create.already"));
            return;
        }
        String name = args[1];
        Clan clan = clanManager.getClanByName(name);
        if(clan != null){
            player.sendMessage(Lang.getString("cmd.create.in_clan"));
            return;
        }
        if(name.length() > MClansX.config.getInt("settings.clans.sizes.clan.name.max")){
            player.sendMessage(MessageFormat.format(Lang.getString("cmd.create.name.too_long"),MClansX.config.getInt("settings.clans.sizes.clan.name.max")));
            return;
        }
        if(name.length() < MClansX.config.getInt("settings.clans.sizes.clan.name.min")){
            player.sendMessage(MessageFormat.format(Lang.getString("cmd.create.name.too_short"), MClansX.config.getInt("settings.clans.sizes.clan.name.min")));
            return;
        }
        if(MClansX.economy != null){
            if(!MClansX.economy.has(player, MClansX.config.getDouble("settings.clans.costs.create"))){
                player.sendMessage(MessageFormat.format(Lang.getString("cmd.create.no_money"),
                        MClansX.config.getInt("settings.clans.costs.create") - MClansX.economy.getBalance(player)));
                return;
            }
            MClansX.economy.withdrawPlayer(player, MClansX.config.getDouble("settings.clans.costs.create"));
        }
        clan = new Clan(name,player.getName());
        clanManager.saveClan(clan);
        player.sendMessage(MessageFormat.format(Lang.getString("cmd.create.success"), clan.getDisplayName()));
    }
}
