package com.github.javanti.mClansX.commands.impl;

import com.github.javanti.mClansX.commands.SubCommand;
import com.github.javanti.mClansX.config.Lang;
import com.github.javanti.mClansX.manager.ClanManager;
import com.github.javanti.mClansX.manager.ClanRequestManager;
import com.github.javanti.mClansX.model.ClanRequest;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.text.MessageFormat;
import java.util.Collection;
import java.util.List;
@RequiredArgsConstructor
public class ShowRequestsSubCommand implements SubCommand {
    private final @NotNull ClanManager clanManager;
    private final @NotNull ClanRequestManager requestManager;
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        return List.of();
    }

    @Override
    public List<String> getSubCommand() {
        return List.of("requests");
    }

    @Override
    public void execute(@NonNull CommandSender sender, @NotNull String label, @NotNull String[] args) {
        if(!(sender instanceof Player player)) return;
        if(clanManager.getClanPlayer(player.getName()) != null){
            sender.sendMessage(Lang.getString("cmd.accept.invite.already"));
            return;
        }
        Collection<ClanRequest> requests = requestManager.getRequests(player.getName());
        if(requests.isEmpty()){
            sender.sendMessage(Lang.getString("cmd.accept.no_requests"));
            return;
        }
        for(ClanRequest request : requests){
            sender.sendMessage(MessageFormat.format(Lang.getString("invite-info"), request.name(), request.clan().getDisplayName()));
        }
    }
}
