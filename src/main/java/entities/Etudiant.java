package entities;

/** Entité persistante : correspond à la table etudiant. */
public class Etudiant {
    // Identifiant généré par Hibernate
    private int id;
    // Nom
    private String nom;
    // Prénom
    private String prenom;
    // Classe fréquentée
    private Classe classe;
    // Compte de connexion
    private Utilisateur utilisateur;

    // Constructeur vide requis par Hibernate.
    public Etudiant() {}

    // Le constructeur initialise les attributs, sans l'identifiant automatique.
    public Etudiant(String nom, String prenom, Classe classe, Utilisateur utilisateur) {
        this.nom = nom;
        this.prenom = prenom;
        this.classe = classe;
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

    // Getter et Setter de classe
    public Classe getClasse() { return classe; }
    public void setClasse(Classe classe) { this.classe = classe; }

    // Getter et Setter de utilisateur
    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }
}
