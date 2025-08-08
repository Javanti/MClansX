package com.github.javanti.mClansX.manager;

import com.github.javanti.mClansX.MClansX;
import com.github.javanti.mClansX.entity.Clan;
import com.github.javanti.mClansX.entity.ClanPlayer;
import com.github.javanti.mClansX.entity.ClanRank;
import com.github.javanti.mClansX.integration.HibernateSessionFactory;
import com.github.javanti.mClansX.model.ClanRequest;
import com.github.javanti.mClansX.repository.ClanPlayerRepository;
import com.github.javanti.mClansX.repository.ClanRepository;
import com.github.javanti.mClansX.repository.ClanStatsRepository;
import com.github.javanti.mClansX.utils.ColorUtilities;
import com.github.javanti.mClansX.utils.Serialization;
import jakarta.validation.constraints.NotNull;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.hibernate.SessionFactory;

import java.text.MessageFormat;
import java.util.*;

public class ClanManager {
    private final ClanRepository clanRepository;
    private final ClanPlayerRepository clanPlayerRepository;
    private final ClanStatsRepository clanStatsRepository;
    private final Map<String, Inventory> inventoryByClanName = new HashMap<>();
    private final ClanRequestManager requestManager;

    public ClanManager(@NotNull ClanRequestManager requestManager) {
        this.requestManager = requestManager;
        SessionFactory factory = HibernateSessionFactory.getSessionFactory();
        clanRepository = new ClanRepository(factory);
        clanPlayerRepository = new ClanPlayerRepository(factory);
        clanStatsRepository = new ClanStatsRepository(factory);
    }

    public ClanPlayer getClanPlayer(@NotNull String playerName) {
        return clanRepository.getClanPlayer(playerName);
    }

    public Clan getClanByName(@NotNull String name) {
        return clanRepository.getClanByName(name.toLowerCase(Locale.ENGLISH));
    }

    public void saveClan(@NotNull Clan clan) {
        clanRepository.saveClan(clan);
    }

    public void deleteClan(Clan clan) {
        clanRepository.deleteClan(clan);
    }

    public List<Clan> getClans() {
        return clanRepository.getClans();
    }

    public void setRank(String rankName, ClanPlayer player) {
        ClanRank rank = getRank(rankName,player.getClan());
        if(rank == null) return;
        player.setRank(rank);
        updatePlayer(player);
    }

    public void joinToClan(Clan clan, Player player) {
        if(player != null && clan != null){
            ClanPlayer clanPlayer = new ClanPlayer(player.getName(),clan,getRank("Player",clan));

            clan.getMembers().add(clanPlayer);
            clan.getStats().maxPlayers = clan.getMembers().size();

            clanPlayerRepository.savePlayer(clanPlayer);
            clanStatsRepository.saveStats(clan.getStats());
            clan.sendWelcome(player);
        }
    }

    public void acceptRequest(ClanRequest cr) {
        Player target = Bukkit.getPlayer(cr.targetName());
        if(target == null) return;
        requestManager.denyRequest(cr);
        joinToClan(cr.clan(),target);
    }

    public void openChest(Player player, @NotNull Clan clan) {
        if(player == null) return;
        player.openInventory(getInventoryOrDefault(clan,true));
    }

    private Inventory createInventory(@NotNull Clan clan) {
        String name = MClansX.config.getString("clan-inventory.name","Сундук клана • &e{clan}");
        int size = MClansX.config.getInt("clan-inventory.size",54);
        return Bukkit.createInventory(null, size, ColorUtilities.toColorText(MessageFormat.format(name,clan.getDisplayName())));
    }

    private Inventory getInventoryOrDefault(Clan clan, boolean loadItems){
        List<ItemStack> items = new ArrayList<>();
        if(loadItems) items = clan.getItemData().stream().map(Serialization::stringToItemStack).toList();

        Inventory inventory = inventoryByClanName.get(clan.getName());
        if(inventory == null){
            inventory = createInventory(clan);
            for(ItemStack itemStack: items){
                inventory.addItem(itemStack);
            }
            inventoryByClanName.put(clan.getName(),inventory);
        }
        return inventory;
    }

    public void saveInventory(Clan clan){
        if(clan == null) return;
        List<String> itemData = Arrays.stream(getInventoryOrDefault(clan,false).getContents()).filter(Objects::nonNull).map(Serialization::itemStackToString).toList();
        clan.setItemData(itemData);
        clanRepository.saveClan(clan);
    }

    public void saveInventories() {
        for (Clan clan : getClans()) {
            saveInventory(clan);
        }
    }

    public void leaveClan(ClanPlayer clanPlayer) {
        Clan clan = clanPlayer.getClan();
        clan.getMembers().remove(clanPlayer);
        clan.getStats().maxPlayers = clan.getMembers().size();
        clanPlayerRepository.deletePlayer(clanPlayer);
        clanStatsRepository.saveStats(clan.getStats());
    }

    public void removeRank(ClanRank rank,Clan clan) {
        clan.getRanks().remove(rank);
        clanRepository.saveClan(clan);
    }

    public void updateRank(ClanRank rank, @NotNull Clan clan) {
        clan.getRanks().add(rank);
        clanRepository.saveClan(clan);

    }

    public void updateStats(@NotNull ClanManager.ClanUpdater updater){
        for(Clan clan : getClans()){
            updater.update(clan);
            clanStatsRepository.saveStats(clan.getStats());
        }
    }

    public void updateStats(@NotNull String playerName, @NotNull ClanManager.ClanUpdater updater){
        ClanPlayer clanPlayer = getClanPlayer(playerName);
        if(clanPlayer != null) {
            updater.update(clanPlayer.getClan());
            clanStatsRepository.saveStats(clanPlayer.getClan().getStats());
        }
    }

    public void updatePlayer(ClanPlayer player) {
        clanPlayerRepository.savePlayer(player);
    }

    public ClanRank getRank(String arg, Clan clan) {
        return clan.getRanks().stream().filter(r -> r.getName().equalsIgnoreCase(arg)).findFirst().orElse(null);
    }

    public ClanPlayer getMember(String name, @NotNull Clan clan) {
        return clanPlayerRepository.getMember(name,clan);
    }

    @FunctionalInterface
    public interface ClanUpdater {
        void update(Clan clan);
    }
}
