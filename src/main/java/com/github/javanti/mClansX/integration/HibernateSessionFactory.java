package com.github.javanti.mClansX.integration;

import com.github.javanti.mClansX.MClansX;
import com.github.javanti.mClansX.entity.*;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.hibernate.service.ServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

import java.util.Properties;

public class HibernateSessionFactory {
    public static SessionFactory getSessionFactory() {

        String host = MClansX.config.getString("sql.host");
        int port = MClansX.config.getInt("sql.port");
        String database = MClansX.config.getString("sql.database");
        String login = MClansX.config.getString("sql.login");
        String password = MClansX.config.getString("sql.password");
        String state = MClansX.config.getString("sql.state","none");
        String log = MClansX.config.getString("sql.log","false");
        String schema = MClansX.config.getString("sql.schema","public");
        String poolSize = MClansX.config.getString("sql.pool-size","1");


        Properties properties = new Properties();
        properties.setProperty("hibernate.connection.driver_class", "com.mysql.cj.jdbc.Driver");
        properties.setProperty("hibernate.connection.url", "jdbc:mysql://" + host + ":" + port + "/" + database + "?useSSL=false&serverTimezone=UTC");
        properties.setProperty("hibernate.connection.username", login);
        properties.setProperty("hibernate.connection.password", password);
        properties.setProperty("hibernate.default_schema", schema);
        properties.setProperty("hibernate.hbm2ddl.auto", state);
        properties.setProperty("hibernate.show_sql", log);
        properties.setProperty("hibernate.format_sql", "true");
        properties.setProperty("hibernate.dialect", "org.hibernate.dialect.MySQL8Dialect");
        properties.setProperty("hibernate.connection.pool_size", poolSize); // Размер пула соединений
        properties.setProperty("hibernate.use_sql_comments", log); // Комментарии в SQL для отладки


        Configuration configuration = new Configuration();
        configuration.setProperties(properties);

        // Регистрируем классы сущностей
        configuration.addAnnotatedClass(Clan.class);
        configuration.addAnnotatedClass(ClanHome.class);
        configuration.addAnnotatedClass(ClanPermission.class);
        configuration.addAnnotatedClass(ClanPlayer.class);
        configuration.addAnnotatedClass(ClanRank.class);
        configuration.addAnnotatedClass(ClanStatistics.class);
        ServiceRegistry serviceRegistry = new StandardServiceRegistryBuilder()
                .applySettings(configuration.getProperties())
                .build();

        return configuration.buildSessionFactory(serviceRegistry);
    }
}
