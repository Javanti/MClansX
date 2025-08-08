package com.github.javanti.mClansX.commands;

import lombok.NonNull;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public interface SubCommand {
    List<String> onTabComplete(@NotNull CommandSender sender, @NotNull String[] args);
    List<String> getSubCommand();
    void execute(@NonNull CommandSender sender, @NotNull String label, @NotNull String[] args);
}
