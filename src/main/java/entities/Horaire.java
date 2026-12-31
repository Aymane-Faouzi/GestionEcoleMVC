package entities;

/** Un créneau de cours récurrent chaque semaine. Les horaires sont stockés en minutes. */
public class Horaire {
    private int id;
    private Module module;
    private int jour;
    private int debut;
    private int fin;
    public Horaire() {}
    public Horaire(Module module, int jour, int debut, int fin) {
        this.module=module; this.jour=jour; this.debut=debut; this.fin=fin;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id=id; }
    public Module getModule() { return module; }
    public void setModule(Module module) { this.module=module; }
    public int getJour() { return jour; }
    public void setJour(int jour) { this.jour=jour; }
    public int getDebut() { return debut; }
    public void setDebut(int debut) { this.debut=debut; }
    public int getFin() { return fin; }
    public void setFin(int fin) { this.fin=fin; }
    public int getDuree() { return fin-debut; }
}
