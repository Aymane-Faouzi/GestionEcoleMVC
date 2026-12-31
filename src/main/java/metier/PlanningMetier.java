package metier;

import dao.HibernateUtil;
import entities.Enseignant;
import entities.Horaire;
import entities.Module;
import entities.ChargeHebdomadaire;
import mvc.HorairesModel;
import securite.CompteConnecte;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import java.util.function.Function;

/** Règles métier et persistance du planning. Aucune requête SQL dans les JSP. */
public final class PlanningMetier {
    public static final int LIMITE_DEFAUT=20*60;
    // Sérialise les modifications de planning et les modifications de modules/profils
    // dans l'application Tomcat : vérification et écriture appartiennent à la même transaction.
    static final Object VERROU = new Object();
    private final SessionFactory factory;
    public PlanningMetier() { this(HibernateUtil.getSessionFactory()); }
    public PlanningMetier(SessionFactory factory) { this.factory=factory; }
    private <T> T transaction(Function<Session,T> travail) {
        try(Session s=factory.openSession()) {
            Transaction tx=s.beginTransaction();
            try { T resultat=travail.apply(s); tx.commit(); return resultat; }
            catch(RuntimeException ex) { if(tx.isActive()) tx.rollback(); throw ex; }
        }
    }
    private static void administrateur(CompteConnecte c) {
        if(c==null || !c.admin()) throw new SecurityException("Accès réservé à l'administration.");
    }
    private static void lecture(CompteConnecte c) {
        if(c==null || (!c.admin() && !c.enseignant())) throw new SecurityException("Accès non autorisé.");
    }
    private static <T> T trouver(Session s,Class<T> type,int id) {
        T objet=id>0?s.get(type,id):null;
        if(objet==null) throw new IllegalArgumentException("Élément introuvable.");
        return objet;
    }
    private static ChargeHebdomadaire charge(Session s,int id) {
        return s.createQuery("from ChargeHebdomadaire c where c.enseignant.id=:id", ChargeHebdomadaire.class)
            .setParameter("id",id).uniqueResult();
    }
    private static int limite(Session s,int id) {
        ChargeHebdomadaire c=charge(s,id);
        return c==null?LIMITE_DEFAUT:c.getMinutesMax();
    }
    private static List<Horaire> horaires(Session s,int id) {
        return s.createQuery("from Horaire h where h.module.enseignant.id=:id order by h.jour,h.debut",Horaire.class)
            .setParameter("id",id).getResultList();
    }
    private static int total(List<Horaire> horaires) {
        return horaires.stream().mapToInt(Horaire::getDuree).sum();
    }
    // Utilisé par les opérations CRUD existantes afin de préserver les contraintes.
    static boolean modulePlanifie(Session s,int moduleId) {
        return s.createQuery("select count(h) from Horaire h where h.module.id=:id",Long.class)
            .setParameter("id",moduleId).getSingleResult()>0;
    }
    static void retirerCharge(Session s,int enseignantId) {
        ChargeHebdomadaire charge=charge(s,enseignantId);
        if(charge!=null) { s.remove(charge); s.flush(); }
    }
    public HorairesModel charger(CompteConnecte compte,int enseignantId,int edit) {
        lecture(compte);
        if(!compte.admin() && edit>0) throw new SecurityException("Modification non autorisée.");
        return transaction(s -> {
            List<Enseignant> choix=List.of();
            Enseignant e;
            if(compte.admin()) {
                choix=s.createQuery("from Enseignant e order by e.nom,e.prenom,e.id",Enseignant.class).getResultList();
                e=enseignantId>0?trouver(s,Enseignant.class,enseignantId):(choix.isEmpty()?null:choix.getFirst());
            } else {
                e=s.createQuery("from Enseignant e where e.utilisateur.id=:id",Enseignant.class)
                    .setParameter("id",compte.id()).uniqueResult();
                if(e==null) throw new IllegalArgumentException("Profil enseignant introuvable.");
                if(enseignantId>0 && enseignantId!=e.getId()) throw new SecurityException("Accès au planning d'un autre enseignant interdit.");
            }
            if(e==null) return new HorairesModel(choix,null,List.of(),List.of(),LIMITE_DEFAUT,0,null);
            int id=e.getId();
            List<Module> modules=s.createQuery("from Module m where m.enseignant.id=:id order by m.nom,m.id",Module.class)
                .setParameter("id",id).getResultList();
            List<Horaire> cours=horaires(s,id);
            Horaire edition=edit==0?null:cours.stream().filter(h->h.getId()==edit).findFirst()
                .orElseThrow(()->new IllegalArgumentException("Créneau introuvable pour cet enseignant."));
            return new HorairesModel(choix,e,modules,cours,limite(s,id),total(cours),edition);
        });
    }
    public static int minute(String valeur) {
        if(valeur==null || !valeur.matches("[0-9]{2}:[0-9]{2}"))
            throw new IllegalArgumentException("Horaire invalide (HH:mm).");
        try {
            LocalTime t=LocalTime.parse(valeur);
            return t.getHour()*60+t.getMinute();
        } catch(java.time.DateTimeException ex) { throw new IllegalArgumentException("Horaire invalide (HH:mm)."); }
    }
    public static int limiteMinutes(String valeur) {
        try {
            int minutes=new BigDecimal(valeur.trim().replace(',','.')).multiply(BigDecimal.valueOf(60)).intValueExact();
            if(minutes>=0 && minutes<=60*60 && minutes%15==0) return minutes;
        } catch(RuntimeException ignored) {}
        throw new IllegalArgumentException("Limite invalide : de 0 à 60 h, par quart d'heure.");
    }
    public void fixerLimite(CompteConnecte c,int enseignantId,int minutes) {
        administrateur(c);
        if(minutes<0 || minutes>60*60 || minutes%15!=0)
            throw new IllegalArgumentException("Limite invalide : de 0 à 60 h, par quart d'heure.");
        synchronized(VERROU) {
            transaction(s -> {
                Enseignant e=trouver(s,Enseignant.class,enseignantId);
                if(total(horaires(s,enseignantId))>minutes)
                    throw new IllegalArgumentException("La nouvelle limite est inférieure aux heures déjà planifiées.");
                ChargeHebdomadaire charge=charge(s,enseignantId);
                if(charge==null) s.persist(new ChargeHebdomadaire(e,minutes));
                else charge.setMinutesMax(minutes);
                return null;
            });
        }
    }
    public void enregistrer(CompteConnecte c,int enseignantId,int edit,int moduleId,int jour,int debut,int fin) {
        administrateur(c);
        if(edit<0 || jour<1 || jour>6 || debut<0 || fin>1439 || fin<=debut)
            throw new IllegalArgumentException("Choisis un jour de lundi à samedi et une heure de fin après l'heure de début.");
        synchronized(VERROU) {
            transaction(s -> {
                trouver(s,Enseignant.class,enseignantId);
                Module m=trouver(s,Module.class,moduleId);
                if(m.getEnseignant().getId()!=enseignantId)
                    throw new IllegalArgumentException("Ce module n'est pas attribué à cet enseignant.");
                Horaire h=edit==0?null:trouver(s,Horaire.class,edit);
                if(h!=null && h.getModule().getEnseignant().getId()!=enseignantId)
                    throw new IllegalArgumentException("Ce créneau n'appartient pas à cet enseignant.");
                List<Horaire> cours=horaires(s,enseignantId);
                int planifie=cours.stream().filter(x->x.getId()!=edit).mapToInt(Horaire::getDuree).sum();
                if(planifie+fin-debut>limite(s,enseignantId))
                    throw new IllegalArgumentException("Limite hebdomadaire dépassée. Réduis la durée du créneau ou adapte la limite.");
                long conflits=s.createQuery(
                    "select count(h) from Horaire h where h.id<>:edit and h.jour=:jour and h.debut<:fin and h.fin>:debut"+
                    " and (h.module.enseignant.id=:ens or h.module.classe.id=:classe)",Long.class)
                    .setParameter("edit",edit).setParameter("jour",jour).setParameter("fin",fin).setParameter("debut",debut)
                    .setParameter("ens",enseignantId).setParameter("classe",m.getClasse().getId()).getSingleResult();
                if(conflits>0) throw new IllegalArgumentException("Conflit : cet enseignant ou cette classe a déjà un cours à cet horaire.");
                if(h==null) s.persist(new Horaire(m,jour,debut,fin));
                else { h.setModule(m); h.setJour(jour); h.setDebut(debut); h.setFin(fin); }
                return null;
            });
        }
    }
    public void supprimer(CompteConnecte c,int enseignantId,int id) {
        administrateur(c);
        synchronized(VERROU) {
            transaction(s -> {
                Horaire h=trouver(s,Horaire.class,id);
                if(h.getModule().getEnseignant().getId()!=enseignantId)
                    throw new IllegalArgumentException("Ce créneau n'appartient pas à cet enseignant.");
                s.remove(h); return null;
            });
        }
    }
}
