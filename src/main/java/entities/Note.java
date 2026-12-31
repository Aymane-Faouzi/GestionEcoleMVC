package entities;

/** Entité persistante : correspond à la table note. */
public class Note {
    // Identifiant généré par Hibernate
    private int id;
    // Note sur 20
    private double valeur;
    // Étudiant évalué
    private Etudiant etudiant;
    // Module évalué
    private Module module;

    // Constructeur vide requis par Hibernate.
    public Note() {}

    // Le constructeur initialise les attributs, sans l'identifiant automatique.
    public Note(double valeur, Etudiant etudiant, Module module) {
        this.valeur = valeur;
        this.etudiant = etudiant;
        this.module = module;
    }

    // Getter et Setter de id
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    // Getter et Setter de valeur
    public double getValeur() { return valeur; }
    public void setValeur(double valeur) { this.valeur = valeur; }

    // Getter et Setter de etudiant
    public Etudiant getEtudiant() { return etudiant; }
    public void setEtudiant(Etudiant etudiant) { this.etudiant = etudiant; }

    // Getter et Setter de module
    public Module getModule() { return module; }
    public void setModule(Module module) { this.module = module; }
}
