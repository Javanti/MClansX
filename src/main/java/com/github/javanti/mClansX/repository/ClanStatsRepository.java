package com.github.javanti.mClansX.repository;

import com.github.javanti.mClansX.entity.ClanStatistics;
import lombok.RequiredArgsConstructor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
@RequiredArgsConstructor
public class ClanStatsRepository {

    private final SessionFactory factory;

    public void saveStats(ClanStatistics statistics){
        try(Session session = factory.openSession()){
            Transaction transaction = session.beginTransaction();
            session.merge(statistics);
            transaction.commit();
        }
    }
}
