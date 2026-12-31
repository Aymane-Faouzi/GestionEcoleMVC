package dao;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/** Initialise Hibernate une seule fois et fournit des sessions au service. */
public final class HibernateUtil {
    private static SessionFactory factory;
    private HibernateUtil() {}

    public static synchronized SessionFactory getSessionFactory() {
        if (factory == null || factory.isClosed()) factory = creerFactory();
        return factory;
    }

    public static SessionFactory creerFactory() {
        Configuration cfg = new Configuration().configure();
        // Les variables permettent de tester ailleurs sans modifier le XML local.
        option(cfg, "hibernate.connection.url", "ecole.db.url", "ECOLE_DB_URL");
        option(cfg, "hibernate.connection.driver_class", "ecole.db.driver", "ECOLE_DB_DRIVER");
        option(cfg, "hibernate.connection.username", "ecole.db.user", "ECOLE_DB_USER");
        option(cfg, "hibernate.connection.password", "ecole.db.password", "ECOLE_DB_PASSWORD");
        option(cfg, "hibernate.dialect", "ecole.db.dialect", "ECOLE_DB_DIALECT");
        option(cfg, "hibernate.hbm2ddl.auto", "ecole.db.ddl", "ECOLE_DB_DDL");
        return cfg.buildSessionFactory();
    }

    private static void option(Configuration cfg, String key, String prop, String env) {
        String value = System.getProperty(prop);
        if (value == null) value = System.getenv(env);
        if (value != null) cfg.setProperty(key, value);
    }

    public static synchronized void fermer() {
        if (factory != null) { factory.close(); factory = null; }
    }
}
