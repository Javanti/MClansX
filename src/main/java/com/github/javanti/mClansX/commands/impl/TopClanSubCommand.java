package com.github.javanti.mClansX.commands.impl;

import com.github.javanti.mClansX.MClansX;
import com.github.javanti.mClansX.commands.SubCommand;
import com.github.javanti.mClansX.config.Lang;
import com.github.javanti.mClansX.entity.Clan;
import com.github.javanti.mClansX.manager.ClanManager;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.apache.commons.lang.math.NumberUtils;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.MessageFormat;
import java.util.List;


@RequiredArgsConstructor
public class TopClanSubCommand implements SubCommand {
    private final @NotNull ClanManager clanManager;
    private static final int CLANS_PER_PAGE = 10;

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        return List.of();
    }

    @Override
    public List<String> getSubCommand() {
        return List.of("top", "list");
    }

    @Override
    public void execute(@NotNull CommandSender sender, @NotNull String label, @NotNull String[] args) {
        int page = (args.length > 1 && NumberUtils.isDigits(args[1])) ? Integer.parseInt(args[1]) - 1 : 0;
        if (page < 0) {
            sender.sendMessage(Lang.getString("cmd.top.page_invalid"));
            return;
        }

        Bukkit.getScheduler().runTaskAsynchronously(MClansX.plugin, () -> {
            List<Clan> clans = clanManager.getClans();
            if (clans.isEmpty()) {
                sender.sendMessage(Lang.getString("cmd.top.no_clans"));
                return;
            }

            List<Clan> show = clans.stream()
                    .sorted((c1, c2) -> Long.compare((long) c2.getStats().getPoints(), (long) c1.getStats().getPoints()))
                    .skip((long) page * CLANS_PER_PAGE)
                    .limit(CLANS_PER_PAGE)
                    .toList();

            if (show.isEmpty()) {
                sender.sendMessage(Lang.getString("cmd.top.page_blank"));
                return;
            }

            int totalPages = BigDecimal.valueOf((double) clans.size() / CLANS_PER_PAGE)
                    .setScale(0, RoundingMode.UP)
                    .intValue();

            sender.sendMessage(MessageFormat.format(Lang.getString("cmd.top.title"), page + 1, totalPages));

            for (int i = 0; i < show.size(); i++) {
                Clan clan = show.get(i);
                sender.sendMessage(MessageFormat.format(Lang.getString("cmd.top.format"),
                        i + 1, clan.getDisplayName(), clan.getOwner().getName(), clan.getStats().getPoints()));
            }

            if (sender instanceof Player player) {
                player.spigot().sendMessage(createNavigationComponent(page, totalPages));
            }
        });
    }

    private TextComponent createNavigationComponent(int page, int totalPages) {
        TextComponent prev = createNavButton(" « Назад ", page > 0, "/clan top " + page, "Прошлая страница");
        TextComponent next = createNavButton(" Вперед » ", (page + 1) < totalPages, "/clan top " + (page + 2), "Следующая страница");

        TextComponent msg = new TextComponent("");
        msg.addExtra(ChatColor.YELLOW + "  ");
        msg.addExtra(prev);
        msg.addExtra(" | ");
        msg.addExtra(next);
        return msg;
    }

    private TextComponent createNavButton(String text, boolean enabled, String command, String hoverText) {
        TextComponent button = new TextComponent(text);
        button.setColor(enabled ? ChatColor.YELLOW : ChatColor.RED);
        if (enabled) {
            button.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, TextComponent.fromLegacyText(ChatColor.YELLOW + hoverText)));
            button.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command));
        }
        return button;
    }
}
