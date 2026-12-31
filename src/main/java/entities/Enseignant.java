package entities;

/** Entité persistante : correspond à la table enseignant. */
public class Enseignant {
    // Identifiant généré par Hibernate
    private int id;
    // Nom
    private String nom;
    // Prénom
    private String prenom;
    // Spécialité
    private String specialite;
    // Compte de connexion
    private Utilisateur utilisateur;

    // Constructeur vide requis par Hibernate.
    public Enseignant() {}

    // Le constructeur initialise les attributs, sans l'identifiant automatique.
    public Enseignant(String nom, String prenom, String specialite, Utilisateur utilisateur) {
        this.nom = nom;
        this.prenom = prenom;
        this.specialite = specialite;
        this.utilisateur = utilisateur;
    }

    // Getter et Setter de id
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    // Getter et Setter de nom
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    // Getter et Setter de prenom
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    // Getter et Setter de specialite
    public String getSpecialite() { return specialite; }
    public void setSpecialite(String specialite) { this.specialite = specialite; }

    // Getter et Setter de utilisateur
    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }
}
