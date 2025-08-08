package com.github.javanti.mClansX.commands.impl;

import com.github.javanti.mClansX.MClansX;
import com.github.javanti.mClansX.commands.SubCommand;
import com.github.javanti.mClansX.config.Lang;
import com.github.javanti.mClansX.utils.ConfigFile;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

import java.util.List;
@RequiredArgsConstructor
public class ReloadConfigSubCommand implements SubCommand {
    private final @NotNull ConfigFile config;
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        return List.of();
    }

    @Override
    public List<String> getSubCommand() {
        return List.of("reload");
    }

    @Override
    public void execute(@NonNull CommandSender sender, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("mClans.admin")) {
            sender.sendMessage(Lang.getString("cmd.no_permissions"));
            return;
        }
        config.reloadConfig();
        MClansX.config = config.getConfig();
        Lang.init();
        sender.sendMessage(Lang.getString("cmd.reload.success"));
    }
}
