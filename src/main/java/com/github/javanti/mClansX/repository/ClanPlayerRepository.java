package com.github.javanti.mClansX.repository;

import com.github.javanti.mClansX.entity.Clan;
import com.github.javanti.mClansX.entity.ClanPlayer;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
@RequiredArgsConstructor
public class ClanPlayerRepository {
    private final @NotNull SessionFactory factory;
    public void savePlayer(ClanPlayer clanPlayer){
        if(clanPlayer != null){
            try (Session session = factory.openSession()) {
                Transaction transaction = session.beginTransaction();
                session.merge(clanPlayer);
                transaction.commit();
            }
        }
    }

    public void deletePlayer(ClanPlayer clanPlayer) {
        try (Session session =factory.openSession()) {
            Transaction transaction = session.beginTransaction();
            session.remove(clanPlayer);
            transaction.commit();
        }
    }

    public ClanPlayer getMember(String name, @NotNull Clan clan) {
        try (Session session = factory.openSession()) {
            return session.createQuery("FROM ClanPlayer WHERE name = :name AND clan = :clan", ClanPlayer.class)
                    .setParameter("name", name)
                    .setParameter("clan", clan)
                    .uniqueResult();
        }
    }
}
