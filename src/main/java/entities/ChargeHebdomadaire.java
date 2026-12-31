package entities;

/** Limite personnalisée, exprimée en minutes par semaine, pour un enseignant. */
public class ChargeHebdomadaire {
    private int id;
    private Enseignant enseignant;
    private int minutesMax;
    public ChargeHebdomadaire() {}
    public ChargeHebdomadaire(Enseignant enseignant,int minutesMax) {
        this.enseignant=enseignant; this.minutesMax=minutesMax;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id=id; }
    public Enseignant getEnseignant() { return enseignant; }
    public void setEnseignant(Enseignant enseignant) { this.enseignant=enseignant; }
    public int getMinutesMax() { return minutesMax; }
    public void setMinutesMax(int minutesMax) { this.minutesMax=minutesMax; }
}
