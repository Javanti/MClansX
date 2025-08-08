package com.github.javanti.mClansX.repository;

import com.github.javanti.mClansX.entity.Clan;
import com.github.javanti.mClansX.entity.ClanPlayer;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;

@RequiredArgsConstructor
public class ClanRepository {
    private final SessionFactory factory;

    public ClanPlayer getClanPlayer(String playerName) {
        try (Session session = factory.openSession()) {
            return session.createQuery("FROM ClanPlayer WHERE name = :playerName", ClanPlayer.class)
                    .setParameter("playerName", playerName)
                    .uniqueResult();
        }
    }

    public Clan getClanByName(String name) {
        try (Session session = factory.openSession()) {
            return session.createQuery("FROM Clan WHERE name = :name", Clan.class)
                    .setParameter("name", name.toUpperCase())
                    .uniqueResult();
        }
    }

    public List<Clan> getClans() {
        try (Session session = factory.openSession()) {
            return session.createQuery("FROM Clan", Clan.class).list();
        }
    }

    public void deleteClan(Clan clan) {
        try (Session session = factory.openSession()) {
            Transaction transaction = session.beginTransaction();
            session.remove(clan);
            transaction.commit();
        }
    }

    public void saveClan(@NotNull Clan clan) {
            try (Session session = factory.openSession()) {
            Transaction transaction = session.beginTransaction();
            session.merge(clan);
            transaction.commit();
        }
    }
}
