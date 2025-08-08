package com.github.javanti.mClansX.commands.impl;

import com.github.javanti.mClansX.commands.SubCommand;
import com.github.javanti.mClansX.config.Lang;
import com.github.javanti.mClansX.entity.ClanPermission;
import com.github.javanti.mClansX.entity.ClanPlayer;
import com.github.javanti.mClansX.manager.ClanManager;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;
@RequiredArgsConstructor
public class ClanChestSubCommand implements SubCommand {
    private final @NotNull ClanManager clanManager;
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        return List.of();
    }

    @Override
    public List<String> getSubCommand() {
        return List.of("chest");
    }

    @Override
    public void execute(@NonNull CommandSender sender, @NotNull String label, @NotNull String[] args) {
        if(!(sender instanceof Player player)){
            sender.sendMessage(Lang.getString("cmd.only_players"));
            return;
        }
        ClanPlayer clanPlayer = clanManager.getClanPlayer(player.getName());
        if(clanPlayer == null){
            sender.sendMessage(Lang.getString("cmd.chest.no_clan"));
            return;
        }
        if(!clanPlayer.getRank().hasPermission(ClanPermission.CHEST)){
            sender.sendMessage(Lang.getString("cmd.chest.no_permission"));
            return;
        }
        clanManager.openChest(player,clanPlayer.getClan());
    }
}
