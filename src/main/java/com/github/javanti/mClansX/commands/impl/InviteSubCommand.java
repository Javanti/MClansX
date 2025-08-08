package com.github.javanti.mClansX.commands.impl;

import com.github.javanti.mClansX.MClansX;
import com.github.javanti.mClansX.commands.SubCommand;
import com.github.javanti.mClansX.config.Lang;
import com.github.javanti.mClansX.entity.ClanPlayer;
import com.github.javanti.mClansX.manager.ClanManager;
import com.github.javanti.mClansX.manager.ClanRequestManager;
import com.github.javanti.mClansX.model.ClanRequest;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.text.MessageFormat;
import java.util.List;

@RequiredArgsConstructor
public class InviteSubCommand implements SubCommand {
    private final @NotNull ClanManager clanManager;
    private final @NotNull ClanRequestManager requestManager;

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        if(args.length == 2) {
            return null;
        }
        return List.of();
    }

    @Override
    public List<String> getSubCommand() {
        return List.of("invite");
    }

    @Override
    public void execute(@NotNull CommandSender sender, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Lang.getString("cmd.only_players"));
            return;
        }

        ClanPlayer clanPlayer = clanManager.getClanPlayer(sender.getName());
        if (clanPlayer == null) {
            sender.sendMessage(Lang.getString("cmd.invite.no_clan"));
            return;
        }

        if (args.length <= 1) {
            sender.sendMessage(Lang.getString("cmd.invite.name_needed"));
            return;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(Lang.getString("cmd.invite.offline"));
            return;
        }

        if (clanManager.getClanPlayer(args[1]) != null) {
            sender.sendMessage(Lang.getString("cmd.invite.already"));
            return;
        }

        if (clanPlayer.getClan().getMembers().size() >= MClansX.config.getInt("settings.clans.size")) {
            sender.sendMessage(MessageFormat.format(Lang.getString("cmd.invite.oversized"), MClansX.config.getInt("settings.clans.size")));
            return;
        }

        player.sendMessage(MessageFormat.format(Lang.getString("cmd.invite.success_sender"), target.getName()));
        target.sendMessage(MessageFormat.format(Lang.getString("cmd.invite.success_target"), sender.getName(), clanPlayer.getClan().getDisplayName()));

        TextComponent deny = createButton("/clan deny", ChatColor.RED, "Отклонить приглашение");
        TextComponent accept = createButton("/clan accept", ChatColor.GREEN, "Принять приглашение");

        TextComponent msg = new TextComponent("Напишите ");
        msg.setColor(ChatColor.YELLOW);
        msg.addExtra(accept);
        msg.addExtra(ChatColor.YELLOW + " для вступления в клан или ");
        msg.addExtra(deny);
        msg.addExtra(ChatColor.YELLOW + " для отклонения приглашения.");
        target.spigot().sendMessage(msg);
        if(requestManager.hasRequest(target.getName(), clanPlayer.getClan())){
            player.sendMessage(Lang.getString("cmd.invite.already_sent"));
            return;
        }requestManager.sendRequest(new ClanRequest(player.getName(), target.getName(), clanPlayer.getClan(), System.currentTimeMillis()));
    }

    private TextComponent createButton(String command, ChatColor color, String hoverText) {
        TextComponent button = new TextComponent(command);
        button.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, TextComponent.fromLegacyText(color + hoverText)));
        button.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command));
        button.setColor(color);
        return button;
    }
}
