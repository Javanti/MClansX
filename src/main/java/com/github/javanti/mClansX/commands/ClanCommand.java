package com.github.javanti.mClansX.commands;

import com.github.javanti.mClansX.commands.impl.*;
import com.github.javanti.mClansX.config.Lang;
import com.github.javanti.mClansX.manager.ClanManager;
import com.github.javanti.mClansX.manager.ClanRequestManager;
import com.github.javanti.mClansX.utils.ConfigFile;
import com.github.javanti.mClansX.utils.Cooldown;
import jakarta.validation.constraints.NotNull;
import lombok.NonNull;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public class ClanCommand extends AbstractCommand{
    private final HelpSubCommand helpSubCommand;
    public ClanCommand(@NonNull String command, @NonNull JavaPlugin plugin, @NotNull ConfigFile configFile, @NotNull ClanManager clanManager,
                       @NotNull ClanRequestManager requestManager, @NotNull Cooldown cooldown) {
        super(command, plugin);
        helpSubCommand = new HelpSubCommand(clanManager);
        registerCommand(helpSubCommand);
        registerCommand(new AcceptSubCommand(clanManager,requestManager));
        registerCommand(new AdminSubCommand(clanManager));
        registerCommand(new ClanChestSubCommand(clanManager));
        registerCommand(new CreateClanSubCommand(clanManager));
        registerCommand(new DeleteClanSubCommand(clanManager));
        registerCommand(new DenySubCommand(clanManager,requestManager));
        registerCommand(new HomeSubCommand(clanManager,cooldown));
        registerCommand(new InfoSubCommand(clanManager));
        registerCommand(new InviteSubCommand(clanManager, requestManager));
        registerCommand(new JoinSubCommand(clanManager));
        registerCommand(new kickClanSubCommand(clanManager));
        registerCommand(new LeaveSubCommand(clanManager));
        registerCommand(new PvpClanSubCommand(clanManager,cooldown));
        registerCommand(new PvpClanSubCommand(clanManager,cooldown));
        registerCommand(new RankSubCommand(clanManager,this));
        registerCommand(new ReloadConfigSubCommand(configFile));
        registerCommand(new RenameSubCommand(clanManager));
        registerCommand(new SetHomeSubCommand(clanManager));
        registerCommand(new SetLeaderClanSubCommand(clanManager));
        registerCommand(new SetRankSubCommand(clanManager));
        registerCommand(new ShowRequestsSubCommand(clanManager, requestManager));
        registerCommand(new StatsSubCommand(clanManager));
        registerCommand(new TakeClanSubCommand(clanManager));
        registerCommand(new TopClanSubCommand(clanManager));
        registerCommand(new TpAllClanSubCommand(clanManager,cooldown));
        registerCommand(new WelcomeSubCommand(clanManager));
        registerCommand(new PaySubCommand(clanManager));





    }

    @Override
    public void noArgs(CommandSender sender, String label) {
        helpSubCommand.execute(sender,label,new String[0]);
    }

    @Override
    public void errorArgs(CommandSender sender, String label) {
        sender.sendMessage(Lang.getString("cmd.unknown"));
    }


}
