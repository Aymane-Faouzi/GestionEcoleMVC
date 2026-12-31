package entities;

/** Entité persistante : correspond à la table module. */
public class Module {
    // Identifiant généré par Hibernate
    private int id;
    // Nom de la matière
    private String nom;
    // Coefficient
    private double coefficient;
    // Enseignant responsable
    private Enseignant enseignant;
    // Classe concernée
    private Classe classe;

    // Constructeur vide requis par Hibernate.
    public Module() {}

    // Le constructeur initialise les attributs, sans l'identifiant automatique.
    public Module(String nom, double coefficient, Enseignant enseignant, Classe classe) {
        this.nom = nom;
        this.coefficient = coefficient;
        this.enseignant = enseignant;
        this.classe = classe;
    }

    // Getter et Setter de id
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    // Getter et Setter de nom
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    // Getter et Setter de coefficient
    public double getCoefficient() { return coefficient; }
    public void setCoefficient(double coefficient) { this.coefficient = coefficient; }

    // Getter et Setter de enseignant
    public Enseignant getEnseignant() { return enseignant; }
    public void setEnseignant(Enseignant enseignant) { this.enseignant = enseignant; }

    // Getter et Setter de classe
    public Classe getClasse() { return classe; }
    public void setClasse(Classe classe) { this.classe = classe; }
}
