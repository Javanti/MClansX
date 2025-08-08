package com.github.javanti.mClansX.commands.impl;

import com.github.javanti.mClansX.commands.SubCommand;
import com.github.javanti.mClansX.config.Lang;
import com.github.javanti.mClansX.manager.ClanManager;
import com.github.javanti.mClansX.manager.ClanRequestManager;
import com.github.javanti.mClansX.model.ClanRequest;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.text.MessageFormat;
import java.util.List;
@RequiredArgsConstructor
public class DenySubCommand implements SubCommand {
    private final @NotNull ClanManager clanManager;
    private final @NotNull ClanRequestManager requestManager;
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        return List.of();
    }

    @Override
    public List<String> getSubCommand() {
        return List.of("deny");
    }

    @Override
    public void execute(@NonNull CommandSender sender, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Lang.getString("cmd.only_players"));
            return;
        }
        if(args.length <= 1){
            sender.sendMessage(Lang.getString("cmd.deny.name_needed"));
            return;
        }
        String clanName = args[1];
        ClanRequest clanRequest = requestManager.getClanRequest(clanName,player.getName());
        if (clanRequest == null) {
            sender.sendMessage(Lang.getString("cmd.deny.no_requests"));
            return;
        }
        if(clanManager.getClanPlayer(player.getName()) != null) {
            sender.sendMessage(Lang.getString("cmd.deny.invite.already"));
            requestManager.denyRequest(clanRequest);
            return;
        }
        requestManager.denyRequest(clanRequest);
        sender.sendMessage(Lang.getString("cmd.deny.invite.success_sender"));
        Player senderP = Bukkit.getPlayer(clanRequest.name());
        if (senderP != null)
            senderP.sendMessage(MessageFormat.format(Lang.getString("cmd.deny.invite.success_target"), sender.getName()));
    }
}
