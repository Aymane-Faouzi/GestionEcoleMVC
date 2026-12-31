package mvc;

import entities.Enseignant;
import entities.Horaire;
import entities.Module;
import java.util.List;
import java.util.Locale;

/** Données du planning hebdomadaire, préparées par le métier. */
public record HorairesModel(List<Enseignant> enseignants, Enseignant enseignant, List<Module> modules,
                            List<Horaire> horaires, int limite, int planifie, Horaire edition) {
    private static final String[] JOURS={"","Lundi","Mardi","Mercredi","Jeudi","Vendredi","Samedi"};
    public int restant() { return limite-planifie; }
    public static String jour(int n) { return n>=1 && n<=6 ? JOURS[n] : ""; }
    public static String heure(int n) { return String.format(Locale.ROOT,"%02d:%02d",n/60,n%60); }
    public static String duree(int n) {
        if(n<0) return "-"+duree(-n);
        return n/60+" h"+(n%60==0?"":" "+String.format(Locale.ROOT,"%02d",n%60));
    }
    public String limiteSaisie() { return java.math.BigDecimal.valueOf(limite).divide(java.math.BigDecimal.valueOf(60)).stripTrailingZeros().toPlainString(); }
}
