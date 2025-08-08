package com.github.javanti.mClansX.commands.impl;

import com.github.javanti.mClansX.MClansX;
import com.github.javanti.mClansX.commands.ClanCommand;
import com.github.javanti.mClansX.commands.SubCommand;
import com.github.javanti.mClansX.config.Lang;
import com.github.javanti.mClansX.entity.Clan;
import com.github.javanti.mClansX.entity.ClanPermission;
import com.github.javanti.mClansX.entity.ClanPlayer;
import com.github.javanti.mClansX.entity.ClanRank;
import com.github.javanti.mClansX.manager.ClanManager;
import com.github.javanti.mClansX.utils.ColorUtilities;
import com.google.common.base.Joiner;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.text.MessageFormat;
import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class RankSubCommand implements SubCommand {
    private final @NotNull ClanManager clanManager;
    private final @NotNull ClanCommand command;
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        return List.of();
    }

    @Override
    public List<String> getSubCommand() {
        return List.of("rank", "ranks");
    }

    @Override
    public void execute(@NonNull CommandSender sender, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(Lang.getString("cmd.only_players"));
            return;
        }
        if (args.length == 1) {
            rankHelp(sender, label);
            return;
        }
        switch (args[1].toLowerCase()) {
            case "new":
            case "create":
                rankCreate(sender, args);
                return;
            case "delete":
            case "remove":
            case "del":
            case "rem":
                rankRemove(sender, args);
                return;
            case "perms":
            case "permissions":
                ranks_permissions(sender);
                return;
            case "list":
                ranks_list(sender);
                return;
        }
        ranks_manage(sender, label, args);
    }

    private void ranks_list(@NonNull CommandSender sender) {
        ClanPlayer clanPlayer = clanManager.getClanPlayer(sender.getName());
        if (clanPlayer == null) {
            sender.sendMessage(Lang.getString("cmd.ranks_list.no_clan"));
            return;
        }
        if(!clanPlayer.getRank().hasPermission(ClanPermission.RANK_MANAGE)) {
            sender.sendMessage(Lang.getString("cmd.ranks_list.no_permission"));
            return;
        }
        Clan clan  = clanPlayer.getClan();
        sender.sendMessage(MessageFormat.format(Lang.getString("cmd.ranks_list.success"), Joiner.on(Lang.getString("cmd.ranks_list.splitter"))
                .join(clan.getRanks().stream().map(ClanRank::getDisplayName).collect(Collectors.toList()))));
    }

    private void ranks_manage(CommandSender sender, String label, String[] args) {
        ClanPlayer clanPlayer = clanManager.getClanPlayer(sender.getName());
        if (clanPlayer == null) {
            sender.sendMessage(Lang.getString("cmd.ranks_manage.no_clan"));
            return;
        }
        if(!clanPlayer.getRank().hasPermission(ClanPermission.RANK_MANAGE)) {
            sender.sendMessage(Lang.getString("cmd.ranks_manage.no_permission"));
            return;
        }
        Clan clan = clanPlayer.getClan();
        ClanRank rank = clanManager.getRank(args[1],clan);
        if (clanManager.getRank(args[1],clan) == null) {
            sender.sendMessage(Lang.getString("cmd.ranks_manage.no_rank"));
            return;
        }
        if (args.length == 2) {
            ranks_manage_info(sender, rank);
            return;
        }
        switch (args[2].toLowerCase()) {
            case "add":
                ranks_manage_add(sender, args, clan, rank);
                return;
            case "take":
            case "remove":
                ranks_manage_remove(sender, args, clan, rank);
                return;
            case "name":
            case "rename":
                ranks_manage_rename(sender, args,clan, rank);
                return;
            case "info":
                ranks_manage_info(sender, rank);
                return;
        }
        command.errorArgs(sender, label);
    }

    private void ranks_manage_info(CommandSender sender, ClanRank rank) {
        sender.sendMessage(MessageFormat.format(Lang.getString("cmd.ranks_manage.info.title"), rank.getDisplayName()));
        sender.sendMessage(MessageFormat.format(Lang.getString("cmd.ranks_manage.info.name"), rank.getDisplayName()));
        sender.sendMessage(MessageFormat.format(Lang.getString("cmd.ranks_manage.info.permissions"), rank.getPermissions().isEmpty() ? ChatColor.RED + "нет" : Joiner.on(", ").join(rank.getPermissions())));
    }

    private void ranks_permissions(@NonNull CommandSender sender) {
        for (ClanPermission perm : ClanPermission.values())
            sender.sendMessage(ChatColor.YELLOW + perm.name() + " - " + perm.getDescription());
    }

    private void rankRemove(@NonNull CommandSender sender, @NotNull String[] args) {
        ClanPlayer clanPlayer = clanManager.getClanPlayer(sender.getName());
        if (clanPlayer == null) {
            sender.sendMessage(Lang.getString("cmd.ranks_remove.no_clan"));
            return;
        }
        if(!clanPlayer.getRank().hasPermission(ClanPermission.RANK_MANAGE)) {
            sender.sendMessage(Lang.getString("cmd.ranks_remove.no_permission"));
            return;
        }
        if (args.length <= 2) {
            sender.sendMessage(Lang.getString("cmd.ranks_remove.name_needed"));
            return;
        }
        Clan clan = clanPlayer.getClan();
        ClanRank rank = clanManager.getRank(args[2],clan);
        if (rank == null) {
            sender.sendMessage(Lang.getString("cmd.ranks_remove.no_rank"));
            return;
        }
        if (rank.getName().equalsIgnoreCase("Leader") || rank.getName().equalsIgnoreCase("Player")) {
            sender.sendMessage(Lang.getString("cmd.ranks_remove.protected"));
            return;
        }
        clanManager.removeRank(rank,clan);
        clan.broadcast(MessageFormat.format(Lang.getString("cmd.ranks_remove.success"), sender.getName(), rank.getDisplayName()));
    }


    private void rankHelp(CommandSender sender, String label) {
        ClanPlayer clanPlayer = clanManager.getClanPlayer(sender.getName());
        if (clanPlayer == null) {
            sender.sendMessage(Lang.getString("cmd.ranks_help.no_clan"));
            return;
        }
        if(!clanPlayer.getRank().hasPermission(ClanPermission.RANK_MANAGE)) {
            sender.sendMessage(Lang.getString("cmd.ranks_help.no_permission"));
            return;
        }

        sender.sendMessage(MessageFormat.format(Lang.getString("cmd.ranks_help.create"), label));
        sender.sendMessage(MessageFormat.format(Lang.getString("cmd.ranks_help.remove"), label));
        sender.sendMessage(MessageFormat.format(Lang.getString("cmd.ranks_help.add"), label));
        sender.sendMessage(MessageFormat.format(Lang.getString("cmd.ranks_help.take"), label));
        sender.sendMessage(MessageFormat.format(Lang.getString("cmd.ranks_help.color"), label));
        sender.sendMessage(MessageFormat.format(Lang.getString("cmd.ranks_help.rename"), label));
        sender.sendMessage(MessageFormat.format(Lang.getString("cmd.ranks_help.info"), label));
        sender.sendMessage(MessageFormat.format(Lang.getString("cmd.ranks_help.list"), label));
        sender.sendMessage(MessageFormat.format(Lang.getString("cmd.ranks_help.permissions"), label));
    }

    private void rankCreate(CommandSender sender, String[] args) {
        ClanPlayer clanPlayer = clanManager.getClanPlayer(sender.getName());
        if (clanPlayer == null) {
            sender.sendMessage(Lang.getString("cmd.ranks_create.no_clan"));
            return;
        }
        if (!clanPlayer.getRank().hasPermission(ClanPermission.RANK_MANAGE)) {
            sender.sendMessage(Lang.getString("cmd.ranks_create.no_permission"));
            return;
        }

        Clan clan = clanPlayer.getClan();
        if (clan.getRanks().size() >= MClansX.config.getInt("settings.ranks.max")) {
            sender.sendMessage(MessageFormat.format(Lang.getString("cmd.ranks_create.many_ranks"), MClansX.config.getInt("settings.ranks.max")));
            return;
        }
        if (args.length < 3) {
            sender.sendMessage(Lang.getString("cmd.ranks_create.name_needed"));
            return;
        }
        String rankName = args[2];
        if (rankName.matches("[A-z]")) {
            sender.sendMessage(Lang.getString("cmd.ranks_create.name_letters"));
            return;
        }

        if (rankName.length() < MClansX.config.getInt("settings.clans.sizes.rank.name.min")) {
            sender.sendMessage(MessageFormat.format(Lang.getString("cmd.ranks_create.name_short"), MClansX.config.getInt("settings.clans.sizes.rank.name.min")));
            return;
        }
        if (rankName.length() > MClansX.config.getInt("settings.clans.sizes.rank.name.max")) {
            sender.sendMessage(MessageFormat.format(Lang.getString("cmd.ranks_create.name_long"), MClansX.config.getInt("settings.clans.sizes.rank.name.max")));
            return;
        }
        if (clanManager.getRank(rankName,clan) != null) {
            sender.sendMessage(Lang.getString("cmd.ranks_create.already"));
            return;
        }
        ClanRank rank = new ClanRank(rankName,clan);
        clan.getRanks().add(rank);
        clanManager.saveClan(clan);
        clan.broadcast(MessageFormat.format(Lang.getString("cmd.ranks_create.success"), sender.getName(), rankName));
    }

    private void ranks_manage_rename(CommandSender sender, String[] args, Clan clan, ClanRank rank) {
        if (rank.getName().equalsIgnoreCase("Leader")) {
            sender.sendMessage(Lang.getString("cmd.ranks_manage.rename.no_leader"));
            return;
        }
        if (rank.getName().equalsIgnoreCase("Player")) {
            sender.sendMessage(Lang.getString("cmd.ranks_manage.rename.no_player"));
            return;
        }
        if (args.length < 4) {
            sender.sendMessage(Lang.getString("cmd.ranks_manage.rename.name_needed"));
            return;
        }

        String name = ColorUtilities.toColorText(args[3]);
        String displayName = ColorUtilities.toColorText(args[3]);

        if (name.length() < MClansX.config.getInt("settings.clans.sizes.rank.name.min")) {
            sender.sendMessage(MessageFormat.format(Lang.getString("cmd.ranks_manage.rename.name_short"), MClansX.config.getInt("settings.clans.sizes.rank.name.min")));
            return;
        }
        if (name.length() > MClansX.config.getInt("settings.clans.sizes.rank.name.max")) {
            sender.sendMessage(MessageFormat.format(Lang.getString("cmd.ranks_manage.rename.name_long"), MClansX.config.getInt("settings.clans.sizes.rank.name.max")));
            return;
        }
        String oldDisplayName = rank.getDisplayName();
        rank.setName(name);
        rank.setDisplayName(displayName);
        clanManager.updateRank(rank,clan);
        clan.broadcast(MessageFormat.format(Lang.getString("cmd.ranks_manage.rename.success"), sender.getName(),oldDisplayName, displayName));
    }

    private void ranks_manage_remove(CommandSender sender, String[] args, Clan clan, ClanRank rank) {
        if (rank.getName().equalsIgnoreCase("Leader")) {
            sender.sendMessage(Lang.getString("cmd.ranks_manage.remove.protected"));
        } else if (args.length == 3) {
            sender.sendMessage(Lang.getString("cmd.ranks_manage.remove.permission_needed"));
        } else {
            ClanPermission permission = ClanPermission.getByName(args[3]);
            if (permission == null) {
                sender.sendMessage(Lang.getString("cmd.ranks_manage.remove.no_permission"));
            } else if (!rank.hasPermission(permission)) {
                sender.sendMessage(Lang.getString("cmd.ranks_manage.remove.permission_missing"));
            } else {
                rank.takePermission(permission);
                clanManager.updateRank(rank,clan);
                clan.broadcast(MessageFormat.format(Lang.getString("cmd.ranks_manage.remove.success"), sender.getName(), rank.getDisplayName(), permission.name()));
            }
        }
    }

    private void ranks_manage_add(CommandSender sender, String[] args, Clan clan, ClanRank rank) {
        if (rank.getName().equalsIgnoreCase("Leader")) {
            sender.sendMessage(Lang.getString("cmd.ranks_manage.add.protected"));
        } else if (args.length == 3) {
            sender.sendMessage(Lang.getString("cmd.ranks_manage.add.permission_needed"));
        } else {
            ClanPermission permission = ClanPermission.getByName(args[3]);
            if (permission == null) {
                sender.sendMessage(Lang.getString("cmd.ranks_manage.add.no_permission"));
            } else {
                rank.addPermission(permission);
                clanManager.updateRank(rank,clan);
                clan.broadcast(MessageFormat.format(Lang.getString("cmd.ranks_manage.add.success"), sender.getName(), rank.getDisplayName(), permission.name()));
            }
        }
    }
}
