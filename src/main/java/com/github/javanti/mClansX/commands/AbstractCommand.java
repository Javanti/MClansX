package com.github.javanti.mClansX.commands;

import lombok.NonNull;
import org.bukkit.command.*;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public abstract class AbstractCommand implements CommandExecutor, TabCompleter {

    protected final Map<String, SubCommand> allSubCommands = new HashMap<>();

    protected AbstractCommand(@NonNull String command, @NonNull JavaPlugin plugin) {
        PluginCommand pluginCommand = plugin.getCommand(command);
        if (pluginCommand != null) {
            pluginCommand.setExecutor(this);
            pluginCommand.setTabCompleter(this);
        }
    }

    public void execute(@NonNull CommandSender sender, @NotNull String label, @NotNull String[] args){
        if(args.length == 0){
            noArgs(sender,label);
            return;
        }
        SubCommand subCommand = allSubCommands.get(args[0].toLowerCase(Locale.ENGLISH));
        if(subCommand == null){
            errorArgs(sender,label);
            return;
        }
        subCommand.execute(sender,label,args);
    }

    public abstract void noArgs(CommandSender sender, String label);
    public abstract void errorArgs(CommandSender sender, String label);

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {
        execute(sender, label, args);
        return true;
    }

    public void registerCommand(@NonNull SubCommand subCommand) {
        for(String subCommandName : subCommand.getSubCommand()){
            allSubCommands.put(subCommandName.toLowerCase(Locale.ENGLISH), subCommand);

        }
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, String[] args) {
        if (args.length == 0) return null;

        List<String> suggestions = new ArrayList<>();
        String currentArg = args[0].toLowerCase(Locale.ENGLISH);

        if (args.length == 1) {
            suggestions.addAll(allSubCommands.keySet().stream()
                    .filter(cmd -> cmd.startsWith(currentArg))
                    .toList());
        } else {
            Optional.ofNullable(allSubCommands.get(currentArg))
                    .map(subCommand -> subCommand.onTabComplete(sender, args))
                    .ifPresent(suggestions::addAll);
        }
        return suggestions;
    }
}