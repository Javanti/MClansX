package com.github.javanti.mClansX.manager;

import com.github.javanti.mClansX.MClansX;
import com.github.javanti.mClansX.config.Lang;
import com.github.javanti.mClansX.entity.Clan;
import com.github.javanti.mClansX.model.ClanRequest;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class ClanRequestManager {
    private final Map<String,ClanRequest> clanRequests = new HashMap<>();
    private final @NotNull JavaPlugin plugin;

    public ClanRequest getClanRequest(String clanName, String targetName){
        return clanRequests.get(generateRequestKey(clanName,targetName));
    }


    public void startRequestTask(){
        Bukkit.getScheduler().runTaskTimer(plugin, () -> clanRequests.values().removeIf((x) -> {
            if (System.currentTimeMillis() - x.createdAt() > MClansX.config.getLong("settings.clans.time.invite") * 1000) {
                Player sender = Bukkit.getPlayer(x.name());
                Player target = Bukkit.getPlayer(x.targetName());
                if(sender != null) sender.sendMessage(MessageFormat.format(Lang.getString("requests.invite.timeout_sender"), x.targetName()));
                if(target != null) target.sendMessage(MessageFormat.format(Lang.getString("requests.invite.timeout_target"), x.clan().getDisplayName()));
                return true;
            }
            return false;
        }),0,20);
    }

    public boolean hasRequest(String targetName, Clan clan) {
        String key = generateRequestKey(clan.getName(),targetName);
        return clanRequests.containsKey(key);
    }

    public void sendRequest(ClanRequest clanRequest) {
        String key = generateRequestKey(clanRequest.clan().getName(),clanRequest.targetName());
        clanRequests.put(key,clanRequest);
    }

    public void denyRequest(ClanRequest clanRequest) {
        String key = generateRequestKey(clanRequest.clan().getName(),clanRequest.targetName());
        clanRequests.remove(key);
    }

    public void denyAllRequest(String targetName) {
        clanRequests.values().removeIf(cr -> cr.targetName().equalsIgnoreCase(targetName));

    }

    public Collection<ClanRequest> getRequests(String targetName) {
        return clanRequests.values().stream().filter(cr -> cr.targetName().equalsIgnoreCase(targetName)).collect(Collectors.toList());
    }

    private String generateRequestKey(String clanName, String targetName){
        return clanName.toLowerCase(Locale.ENGLISH)+"_" + targetName.toLowerCase(Locale.ENGLISH);
    }
}
