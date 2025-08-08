package com.github.javanti.mClansX.commands.impl;

import com.github.javanti.mClansX.MClansX;
import com.github.javanti.mClansX.commands.SubCommand;
import com.github.javanti.mClansX.config.Lang;
import com.github.javanti.mClansX.entity.Clan;
import com.github.javanti.mClansX.manager.ClanManager;
import com.github.javanti.mClansX.manager.ClanRequestManager;
import com.github.javanti.mClansX.model.ClanRequest;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.text.MessageFormat;
import java.util.List;
@RequiredArgsConstructor
public class AcceptSubCommand implements SubCommand {
    private final @NotNull ClanManager clanManager;
    private final @NotNull ClanRequestManager requestManager;
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        return List.of();
    }

    @Override
    public List<String> getSubCommand() {
        return List.of("accept");
    }

    @Override
    public void execute(@NonNull CommandSender sender, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Lang.getString("cmd.only_players"));
            return;
        }
        if(args.length <= 1) {
            sender.sendMessage(Lang.getString("cmd.accept.name_needed"));
            return;
        }

        if(clanManager.getClanPlayer(player.getName()) != null) {
            sender.sendMessage(Lang.getString("cmd.accept.invite.already"));
            requestManager.denyAllRequest(player.getName());
            return;
        }

        String clanName = args[1];
        ClanRequest clanRequest = requestManager.getClanRequest(clanName,player.getName());
        if(clanRequest == null){
            sender.sendMessage(Lang.getString("cmd.accept.no_requests"));
            return;
        }
        Clan clan = clanRequest.clan();
        if (clan.getMembers().size() >= MClansX.config.getInt("settings.clans.size")) {
            sender.sendMessage(Lang.getString("cmd.accept.oversized"));
            requestManager.denyRequest(clanRequest);
            return;
    }
        clanManager.acceptRequest(clanRequest);
        clanRequest.clan().broadcast(MessageFormat.format(Lang.getString("cmd.accept.invite.success"), sender.getName(), clanRequest.name()));
    }


}
