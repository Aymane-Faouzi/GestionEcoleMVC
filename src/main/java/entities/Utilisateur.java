package entities;

/** Entité persistante : correspond à la table utilisateur. */
public class Utilisateur {
    // Identifiant généré par Hibernate
    private int id;
    // Adresse de connexion
    private String email;
    // Mot de passe haché (jamais en clair)
    private String motDePasseHash;
    // ADMIN, ENSEIGNANT ou ETUDIANT
    private String role;

    // Constructeur vide requis par Hibernate.
    public Utilisateur() {}

    // Le constructeur initialise les attributs, sans l'identifiant automatique.
    public Utilisateur(String email, String motDePasseHash, String role) {
        this.email = email;
        this.motDePasseHash = motDePasseHash;
        this.role = role;
    }

    // Getter et Setter de id
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    // Getter et Setter de email
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    // Getter et Setter de motDePasseHash
    public String getMotDePasseHash() { return motDePasseHash; }
    public void setMotDePasseHash(String motDePasseHash) { this.motDePasseHash = motDePasseHash; }

    // Getter et Setter de role
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
