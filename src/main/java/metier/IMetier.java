package metier;

import java.util.Map;
import mvc.EcoleModel;
import securite.CompteConnecte;

/** Services de l'école : règles métier entre DAO et Servlet. */
public interface IMetier {
    CompteConnecte authentifier(String email, String motDePasse);
    boolean compteActif(CompteConnecte compte);
    EcoleModel charger(String page, CompteConnecte compte, int idEdition);
    void enregistrer(String page, CompteConnecte compte, Map<String, String> formulaire);
    void supprimer(String page, CompteConnecte compte, int id);
    void changerMotDePasse(CompteConnecte compte, String ancien, String nouveau);
    void initialiserDemo();
}
