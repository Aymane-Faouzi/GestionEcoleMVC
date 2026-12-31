package entities;

/** Entité persistante : correspond à la table classe. */
public class Classe {
    // Identifiant généré par Hibernate
    private int id;
    // Nom de la classe
    private String nom;

    // Constructeur vide requis par Hibernate.
    public Classe() {}

    // Le constructeur initialise les attributs, sans l'identifiant automatique.
    public Classe(String nom) {
        this.nom = nom;
    }

    // Getter et Setter de id
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    // Getter et Setter de nom
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
}
