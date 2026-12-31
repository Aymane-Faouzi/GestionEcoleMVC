package mvc;

import java.util.Locale;

/** Petite classe utilitaire pour afficher les données sans injecter du HTML. */
public final class Vue {
    private Vue() {}
    public static String h(Object objet) {
        if(objet==null) return "";
        return objet.toString().replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
            .replace("\"","&quot;").replace("'","&#39;");
    }
    public static String selected(int id, int choisi) { return id==choisi ? " selected" : ""; }
    public static String nombre(double n) { return String.format(Locale.FRANCE,"%.1f",n); }
}
