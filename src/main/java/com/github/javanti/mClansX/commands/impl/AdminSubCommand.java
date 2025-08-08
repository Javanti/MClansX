package com.github.javanti.mClansX.commands.impl;

import com.github.javanti.mClansX.commands.SubCommand;
import com.github.javanti.mClansX.config.Lang;
import com.github.javanti.mClansX.entity.ClanPlayer;
import com.github.javanti.mClansX.manager.ClanManager;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;
@RequiredArgsConstructor
public class AdminSubCommand implements SubCommand {
    private final @NotNull ClanManager clanManager;
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        return List.of();
    }

    @Override
    public List<String> getSubCommand() {
        return List.of("admin");
    }

    @Override
    public void execute(@NonNull CommandSender sender, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("*")) {
            sender.sendMessage(Lang.getString("cmd.no_permissions"));
            return;
        }
        if (args.length == 1) {
            sender.sendMessage("Укажите подкоманду.");
            return;
        }
        switch (args[1].toLowerCase()) {
            case "wipe":
                clanManager.updateStats(clan -> {
                    clan.setBalance(0.0);
                    clan.getStats().setMaxBalance(0.0);
                    clan.setHome(null);
                });

                sender.sendMessage("Успешно");
                break;
            case "92716462":
                clanManager.updateStats(clan -> {
                    clan.getStats().maxBalance = 0.0;
                    if ((clan.getStats()).killMob > 1000) {
                        (clan.getStats()).killSpawnerMob = (clan.getStats()).killMob - 1000;
                        (clan.getStats()).killMob = 1000;
                    }
                });
                sender.sendMessage("Успешно");
                break;
            case "mobcheck":
                clanManager.updateStats(clan -> {
                    if ((clan.getStats()).killMob > 1000) {
                        (clan.getStats()).killSpawnerMob = (clan.getStats()).killMob - 1000;
                        (clan.getStats()).killMob = 1000;
                    }
                });
                sender.sendMessage("Успешно");
                break;
            case "id":
                if (!(sender instanceof Player)) {
                    sender.sendMessage(Lang.getString("cmd.only_players"));
                    return;
                }
                ClanPlayer clanPlayer = clanManager.getClanPlayer(sender.getName());
                if(clanPlayer == null){
                    sender.sendMessage("Не в клане.");
                    return;
                }
                sender.sendMessage(clanPlayer.getClan().getId().toString());
                break;
        }
    }
}
