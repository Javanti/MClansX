package com.github.javanti.mClansX;

import com.github.javanti.mClansX.commands.CCCommand;
import com.github.javanti.mClansX.commands.ClanCommand;
import com.github.javanti.mClansX.config.Lang;
import com.github.javanti.mClansX.entity.Clan;
import com.github.javanti.mClansX.entity.ClanPermission;
import com.github.javanti.mClansX.entity.ClanPlayer;
import com.github.javanti.mClansX.entity.ClanRank;
import com.github.javanti.mClansX.listener.EventListener;
import com.github.javanti.mClansX.listener.StatsListener;
import com.github.javanti.mClansX.manager.ClanManager;
import com.github.javanti.mClansX.manager.ClanRequestManager;
import com.github.javanti.mClansX.utils.ConfigFile;
import com.github.javanti.mClansX.utils.Cooldown;
import com.github.javanti.mClansX.utils.Logger;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import ru.jampire.massistant.modules.chat.manager.ChatManager;

import java.text.MessageFormat;
import java.util.Objects;


public class MClansX extends JavaPlugin {
    public static FileConfiguration config;
    public static JavaPlugin plugin;
    public static Economy economy = null;
    private ClanManager clanManager;

    private void setupEconomy() {
        RegisteredServiceProvider<Economy> economyProvider = Bukkit.getServicesManager().getRegistration(Economy.class);
        if (economyProvider != null) {
            economy = economyProvider.getProvider();
        }
    }
    @Override
    public void onEnable() {
        long time = System.currentTimeMillis();
        plugin = this;
        setupEconomy();

        ConfigFile configFile = new ConfigFile(this, "config.yml");
        configFile.saveDefaultConfig();
        config = configFile.getConfig();
        Lang.init();

        ClanRequestManager requestManager = new ClanRequestManager(this);
        requestManager.startRequestTask();
        clanManager = new ClanManager(requestManager);

        Cooldown cooldown = new Cooldown();
        new ClanCommand("clan", this, configFile, clanManager,requestManager,cooldown);
        Objects.requireNonNull(getCommand("cc")).setExecutor(new CCCommand());

        PluginManager pluginManager = Bukkit.getPluginManager();
        pluginManager.registerEvents(new EventListener(clanManager), this);
        pluginManager.registerEvents(new StatsListener(clanManager,this), this);

        if(config.getBoolean("enable-mAssist")){
            ChatManager.getInstance().registerMode('%', event -> {
                ClanPlayer clanPlayer = clanManager.getClanPlayer(event.getPlayer().getName());
                if(clanPlayer == null){
                    event.getPlayer().sendMessage(Lang.getString("chat.no_clan"));
                    event.setCancelled(true);
                    return;
                }

                if(!clanPlayer.getRank().hasPermission(ClanPermission.CHAT)){
                    event.getPlayer().sendMessage(Lang.getString("chat.no_permission"));
                    event.setCancelled(true);
                    return;
                }
                ClanRank rank = clanPlayer.getRank();
                event.getRecipients().clear();
                Clan clan = clanPlayer.getClan();
                for (ClanPlayer member :clan.getMembers()) {
                    if (member.getPlayer() != null)
                        event.getRecipients().add(member.getPlayer());
                }
                event.setFormat(MessageFormat.format(Lang.getString("chat.format"), rank.getDisplayName()));
            });
            ChatManager.getInstance().registerPlaceholder("!clan!", event -> {
                ClanPlayer clanPlayer = clanManager.getClanPlayer(event.getPlayer().getName());
                return (clanPlayer == null || clanPlayer.getClan().getDisplayName().contains(ChatColor.STRIKETHROUGH.toString())) ? "" : MessageFormat.format(Lang.getString("clan.tag.format"), clanPlayer.getClan().getDisplayName());
            });
        }

        Logger.info(MessageFormat.format(Lang.getString("plugin.enabled"), System.currentTimeMillis() - time));
    }

    @Override
    public void onDisable() {
        if(clanManager != null) clanManager.saveInventories();
        Bukkit.getScheduler().cancelTasks(this);
        Logger.info(Lang.getString("plugin.disabled"));
    }
}
