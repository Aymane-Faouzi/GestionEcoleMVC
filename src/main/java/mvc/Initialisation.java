package mvc;

import dao.HibernateUtil;
import metier.MetierImpl;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

/** Tomcat appelle ce listener au lancement et à l'arrêt de l'application. */
public class Initialisation implements ServletContextListener {
    @Override public void contextInitialized(ServletContextEvent event) {
        // Initialiser Hibernate, générer les tables et le jeu de données de démonstration.
        MetierImpl metier = new MetierImpl();
        metier.initialiserDemo();
        // Une instance partagée du métier, avec une Session Hibernate par transaction.
        event.getServletContext().setAttribute("metier", metier);
    }
    @Override public void contextDestroyed(ServletContextEvent event) {
        HibernateUtil.fermer();
    }
}
