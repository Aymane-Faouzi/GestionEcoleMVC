package metier;

import dao.DaoImpl;
import dao.IDao;
import dao.HibernateUtil;
import entities.Classe;
import entities.Enseignant;
import entities.Etudiant;
import entities.Module;
import entities.Note;
import entities.Utilisateur;
import mvc.EcoleModel;
import securite.CompteConnecte;
import securite.MotDePasse;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import java.util.*;
import java.util.function.Function;

/**
 * Couche métier : vérifie les règles d'accès et de cohérence des données,
 * puis délègue le CRUD à la couche DAO. Une transaction par action.
 */
public class MetierImpl implements IMetier {
    private final SessionFactory factory;

    public MetierImpl() { this(HibernateUtil.getSessionFactory()); }
    public MetierImpl(SessionFactory factory) { this.factory = factory; }

    private <T> T transaction(Function<Session,T> travail) {
        try (Session session = factory.openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                T resultat = travail.apply(session);
                tx.commit();
                return resultat;
            } catch (RuntimeException ex) {
                if (tx.isActive()) tx.rollback();
                throw ex;
            }
        }
    }
    private <T> IDao<T> dao(Session s, Class<T> type) { return new DaoImpl<>(s, type); }

    @Override public CompteConnecte authentifier(String email, String motDePasse) {
        if (email == null || motDePasse == null || email.length() > 190) return null;
        return transaction(s -> {
            List<Utilisateur> comptes = dao(s, Utilisateur.class).rechercher(
                "from Utilisateur u where lower(u.email) = :email",
                Map.of("email", email.trim().toLowerCase(Locale.ROOT)));
            if (comptes.isEmpty()) return null;
            Utilisateur u = comptes.getFirst();
            return MotDePasse.verifier(motDePasse, u.getMotDePasseHash())
                ? new CompteConnecte(u.getId(), u.getEmail(), u.getRole()) : null;
        });
    }
    @Override public boolean compteActif(CompteConnecte compte) {
        if (compte == null) return false;
        return transaction(s -> {
            Utilisateur u = dao(s, Utilisateur.class).consulter(compte.id());
            return u != null && u.getRole().equals(compte.role());
        });
    }

    private void autoriser(CompteConnecte c, String page, boolean ecriture) {
        if (c == null) throw new SecurityException("Connexion requise.");
        boolean permis = switch (page) {
            case "accueil", "compte" -> !ecriture;
            case "classes", "enseignants" -> c.admin();
            case "etudiants", "modules" -> c.admin() || (!ecriture && (c.enseignant() || (c.etudiant() && page.equals("modules"))));
            case "notes" -> c.admin() || c.enseignant() || (!ecriture && c.etudiant());
            default -> false;
        };
        if (!permis) throw new SecurityException("Accès non autorisé.");
    }

    private Enseignant enseignant(Session s, CompteConnecte c) {
        List<Enseignant> l = dao(s, Enseignant.class).rechercher(
            "from Enseignant e where e.utilisateur.id = :id", Map.of("id", c.id()));
        if (l.isEmpty()) throw new IllegalArgumentException("Profil enseignant introuvable.");
        return l.getFirst();
    }
    private Etudiant etudiant(Session s, CompteConnecte c) {
        List<Etudiant> l = dao(s, Etudiant.class).rechercher(
            "from Etudiant e where e.utilisateur.id = :id", Map.of("id", c.id()));
        if (l.isEmpty()) throw new IllegalArgumentException("Profil étudiant introuvable.");
        return l.getFirst();
    }
    private <T> T trouver(Session s, Class<T> type, int id) {
        T objet = dao(s,type).consulter(id);
        if (objet == null) throw new IllegalArgumentException("Élément introuvable.");
        return objet;
    }

    @Override public EcoleModel charger(String page, CompteConnecte compte, int idEdition) {
        autoriser(compte, page, false);
        if (idEdition > 0) autoriser(compte, page, true);
        return transaction(s -> {
            EcoleModel m = new EcoleModel();
            m.page = page;
            m.titre = switch(page) {
                case "classes" -> "Classes";
                case "etudiants" -> "Étudiants";
                case "enseignants" -> "Enseignants";
                case "modules" -> "Modules";
                case "notes" -> "Notes";
                case "compte" -> "Mon compte";
                default -> "Tableau de bord";
            };
            if (compte.admin()) {
                m.classes = dao(s, Classe.class).lister();
                m.etudiants = dao(s, Etudiant.class).lister();
                m.enseignants = dao(s, Enseignant.class).lister();
                m.modules = dao(s, Module.class).lister();
                m.notes = dao(s, Note.class).lister();
            } else if (compte.enseignant()) {
                m.profilEnseignant = enseignant(s, compte);
                int id = m.profilEnseignant.getId();
                m.modules = dao(s, Module.class).rechercher(
                    "from Module m where m.enseignant.id = :id order by m.nom", Map.of("id", id));
                m.etudiants = dao(s, Etudiant.class).rechercher(
                    "from Etudiant e where e.classe.id in (select m.classe.id from Module m where m.enseignant.id = :id) order by e.nom",
                    Map.of("id", id));
                m.notes = dao(s, Note.class).rechercher(
                    "from Note n where n.module.enseignant.id = :id order by n.id", Map.of("id", id));
            } else {
                m.profilEtudiant = etudiant(s, compte);
                m.modules = dao(s, Module.class).rechercher(
                    "from Module m where m.classe.id = :id order by m.nom",
                    Map.of("id", m.profilEtudiant.getClasse().getId()));
                m.notes = dao(s, Note.class).rechercher(
                    "from Note n where n.etudiant.id = :id order by n.id", Map.of("id", m.profilEtudiant.getId()));
                double total=0, coeff=0;
                for (Note n : m.notes) { total += n.getValeur()*n.getModule().getCoefficient(); coeff += n.getModule().getCoefficient(); }
                m.moyenne = coeff == 0 ? null : total/coeff;
            }
            if (idEdition > 0) m.edition = switch(page) {
                case "classes" -> trouver(s, Classe.class, idEdition);
                case "etudiants" -> trouver(s, Etudiant.class, idEdition);
                case "enseignants" -> trouver(s, Enseignant.class, idEdition);
                case "modules" -> trouver(s, Module.class, idEdition);
                case "notes" -> {
                    Note n = trouver(s, Note.class, idEdition);
                    verifierModule(s, compte, n.getModule());
                    yield n;
                }
                default -> throw new IllegalArgumentException("Modification indisponible.");
            };
            return m;
        });
    }

    private String texte(Map<String,String> f, String champ, int max) {
        String val = f.getOrDefault(champ, "").trim();
        if (val.isEmpty() || val.length() > max) throw new IllegalArgumentException("Champ " + champ + " invalide ou manquant.");
        return val;
    }
    private int identifiant(Map<String,String> f, String champ, boolean zeroAutorise) {
        try {
            int id = Integer.parseInt(f.getOrDefault(champ, zeroAutorise ? "0" : ""));
            if (id > 0 || (zeroAutorise && id == 0)) return id;
        } catch (NumberFormatException ignored) {}
        throw new IllegalArgumentException("Identifiant invalide : " + champ);
    }
    private double nombre(Map<String,String> f, String champ, double min, double max) {
        try {
            double d = Double.parseDouble(f.getOrDefault(champ,"").replace(',', '.'));
            if (Double.isFinite(d) && d >= min && d <= max) return d;
        } catch (NumberFormatException ignored) {}
        throw new IllegalArgumentException(champ + " doit être compris entre " + min + " et " + max + ".");
    }

    private String email(Map<String,String> f) {
        String e = texte(f, "email", 190).toLowerCase(Locale.ROOT);
        if (!e.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
            throw new IllegalArgumentException("Adresse email invalide.");
        return e;
    }

    private Utilisateur compteProfil(Session s, Utilisateur u, String role, Map<String,String> f) {
        String e = email(f);
        int id = u == null ? 0 : u.getId();
        long nb = dao(s, Utilisateur.class).compter(
            "select count(u) from Utilisateur u where lower(u.email) = :email and u.id <> :id",
            Map.of("email",e,"id",id));
        if (nb > 0) throw new IllegalArgumentException("Cette adresse email est déjà utilisée.");
        String password = f.getOrDefault("motDePasse","");
        if (u == null) {
            u = new Utilisateur(e, MotDePasse.hacher(password), role);
            dao(s, Utilisateur.class).ajouter(u);
        } else {
            u.setEmail(e);
            if (!password.isEmpty()) u.setMotDePasseHash(MotDePasse.hacher(password));
        }
        return u;
    }

    private void verifierModule(Session s, CompteConnecte compte, Module module) {
        if (compte.admin()) return;
        if (compte.enseignant() && module.getEnseignant().getId() == enseignant(s,compte).getId()) return;
        throw new SecurityException("Ce module ne t'est pas attribué.");
    }
    private void pasDeDependance(Session s, Class<?> type, String hql, int id, String message) {
        if (dao(s,type).compter(hql,Map.of("id",id)) > 0) throw new IllegalArgumentException(message);
    }

    @Override public void enregistrer(String page, CompteConnecte compte, Map<String,String> f) {
        autoriser(compte,page,true);
        synchronized(PlanningMetier.VERROU) { transaction(s -> {
            int id = identifiant(f,"id",true);
            switch(page) {
                case "classes" -> {
                    String nom = texte(f,"nom",100);
                    if (dao(s,Classe.class).compter("select count(c) from Classe c where lower(c.nom)=:nom and c.id<>:id",
                        Map.of("nom",nom.toLowerCase(Locale.ROOT),"id",id)) > 0)
                        throw new IllegalArgumentException("Cette classe existe déjà.");
                    if(id==0) dao(s,Classe.class).ajouter(new Classe(nom));
                    else trouver(s,Classe.class,id).setNom(nom);
                }
                case "etudiants" -> {
                    String nom=texte(f,"nom",100), prenom=texte(f,"prenom",100);
                    Classe classe=trouver(s,Classe.class,identifiant(f,"classeId",false));
                    Etudiant e=id==0?null:trouver(s,Etudiant.class,id);
                    if(e!=null && e.getClasse().getId()!=classe.getId())
                        pasDeDependance(s,Note.class,"select count(n) from Note n where n.etudiant.id=:id",id,
                            "Supprime d'abord les notes avant de changer la classe de cet étudiant.");
                    Utilisateur u=compteProfil(s,e==null?null:e.getUtilisateur(),"ETUDIANT",f);
                    if(e==null) dao(s,Etudiant.class).ajouter(new Etudiant(nom,prenom,classe,u));
                    else { e.setNom(nom); e.setPrenom(prenom); e.setClasse(classe); }
                }
                case "enseignants" -> {
                    String nom=texte(f,"nom",100), prenom=texte(f,"prenom",100), specialite=texte(f,"specialite",100);
                    Enseignant e=id==0?null:trouver(s,Enseignant.class,id);
                    Utilisateur u=compteProfil(s,e==null?null:e.getUtilisateur(),"ENSEIGNANT",f);
                    if(e==null) dao(s,Enseignant.class).ajouter(new Enseignant(nom,prenom,specialite,u));
                    else { e.setNom(nom); e.setPrenom(prenom); e.setSpecialite(specialite); }
                }
                case "modules" -> {
                    String nom=texte(f,"nom",120);
                    double coefficient=nombre(f,"coefficient",0.1,100);
                    Classe classe=trouver(s,Classe.class,identifiant(f,"classeId",false));
                    Enseignant ens=trouver(s,Enseignant.class,identifiant(f,"enseignantId",false));
                    if(dao(s,Module.class).compter("select count(m) from Module m where lower(m.nom)=:nom and m.classe.id=:classe and m.id<>:id",
                        Map.of("nom",nom.toLowerCase(Locale.ROOT),"classe",classe.getId(),"id",id))>0)
                        throw new IllegalArgumentException("Ce module existe déjà dans la classe.");
                    if(id==0) dao(s,Module.class).ajouter(new Module(nom,coefficient,ens,classe));
                    else {
                        Module m=trouver(s,Module.class,id);
                        if((m.getClasse().getId()!=classe.getId() || m.getEnseignant().getId()!=ens.getId())
                                && PlanningMetier.modulePlanifie(s,id))
                            throw new IllegalArgumentException("Supprime d'abord les créneaux de ce module avant de changer sa classe ou son enseignant.");
                        if(m.getClasse().getId()!=classe.getId()) pasDeDependance(s,Note.class,
                            "select count(n) from Note n where n.module.id=:id",id,
                            "Supprime d'abord les notes avant de changer la classe de ce module.");
                        m.setNom(nom); m.setCoefficient(coefficient); m.setEnseignant(ens); m.setClasse(classe);
                    }
                }
                case "notes" -> {
                    double valeur=nombre(f,"valeur",0,20);
                    Etudiant e=trouver(s,Etudiant.class,identifiant(f,"etudiantId",false));
                    Module m=trouver(s,Module.class,identifiant(f,"moduleId",false));
                    verifierModule(s,compte,m);
                    if(e.getClasse().getId()!=m.getClasse().getId())
                        throw new IllegalArgumentException("L'étudiant doit appartenir à la classe du module.");
                    if(dao(s,Note.class).compter("select count(n) from Note n where n.etudiant.id=:e and n.module.id=:m and n.id<>:id",
                        Map.of("e",e.getId(),"m",m.getId(),"id",id))>0)
                        throw new IllegalArgumentException("Une note existe déjà pour cet étudiant et ce module. Modifie-la.");
                    if(id==0) dao(s,Note.class).ajouter(new Note(valeur,e,m));
                    else {
                        Note n=trouver(s,Note.class,id);
                        verifierModule(s,compte,n.getModule());
                        n.setValeur(valeur); n.setEtudiant(e); n.setModule(m);
                    }
                }
                default -> throw new IllegalArgumentException("Action inconnue.");
            }
            return null;
        }); }
    }

    @Override public void supprimer(String page, CompteConnecte compte, int id) {
        autoriser(compte,page,true);
        synchronized(PlanningMetier.VERROU) { transaction(s -> {
            switch(page) {
                case "classes" -> {
                    pasDeDependance(s,Etudiant.class,"select count(e) from Etudiant e where e.classe.id=:id",id,
                        "Cette classe contient des étudiants.");
                    pasDeDependance(s,Module.class,"select count(m) from Module m where m.classe.id=:id",id,
                        "Cette classe contient des modules.");
                    dao(s,Classe.class).supprimer(trouver(s,Classe.class,id));
                }
                case "etudiants" -> {
                    Etudiant e=trouver(s,Etudiant.class,id);
                    pasDeDependance(s,Note.class,"select count(n) from Note n where n.etudiant.id=:id",id,
                        "Supprime d'abord les notes de cet étudiant.");
                    Utilisateur u=e.getUtilisateur();
                    dao(s,Etudiant.class).supprimer(e);
                    s.flush(); dao(s,Utilisateur.class).supprimer(u);
                }
                case "enseignants" -> {
                    Enseignant e=trouver(s,Enseignant.class,id);
                    pasDeDependance(s,Module.class,"select count(m) from Module m where m.enseignant.id=:id",id,
                        "Réattribue ou supprime d'abord les modules de cet enseignant.");
                    Utilisateur u=e.getUtilisateur();
                    PlanningMetier.retirerCharge(s,id);
                    dao(s,Enseignant.class).supprimer(e);
                    s.flush(); dao(s,Utilisateur.class).supprimer(u);
                }
                case "modules" -> {
                    if(PlanningMetier.modulePlanifie(s,id))
                        throw new IllegalArgumentException("Supprime d'abord les créneaux de ce module dans le planning.");
                    pasDeDependance(s,Note.class,"select count(n) from Note n where n.module.id=:id",id,
                        "Supprime d'abord les notes de ce module.");
                    dao(s,Module.class).supprimer(trouver(s,Module.class,id));
                }
                case "notes" -> {
                    Note n=trouver(s,Note.class,id); verifierModule(s,compte,n.getModule());
                    dao(s,Note.class).supprimer(n);
                }
                default -> throw new IllegalArgumentException("Suppression indisponible.");
            }
            return null;
        }); }
    }

    @Override public void changerMotDePasse(CompteConnecte compte, String ancien, String nouveau) {
        if(compte==null) throw new SecurityException("Connexion requise.");
        transaction(s -> {
            Utilisateur u=trouver(s,Utilisateur.class,compte.id());
            if(!MotDePasse.verifier(ancien,u.getMotDePasseHash())) throw new IllegalArgumentException("Ancien mot de passe incorrect.");
            u.setMotDePasseHash(MotDePasse.hacher(nouveau)); return null;
        });
    }

    /** Jeu de données fictives, uniquement au premier lancement sur une base vide. */
    @Override public void initialiserDemo() {
        transaction(s -> {
            if (!dao(s,Utilisateur.class).lister().isEmpty()) return null;
            boolean demo=!"false".equalsIgnoreCase(System.getenv("ECOLE_DEMO"));
            String password=System.getenv("ECOLE_ADMIN_PASSWORD");
            if(!demo && (password==null || password.isBlank()))
                throw new IllegalStateException("Configurer ECOLE_ADMIN_PASSWORD avant le premier démarrage hors mode démo.");
            Utilisateur admin=new Utilisateur("admin@ecole.test",MotDePasse.hacher(password==null?"Admin2026!":password),"ADMIN");
            dao(s,Utilisateur.class).ajouter(admin);
            if(!demo) return null;
            Classe c1=new Classe("2CI - Informatique"), c2=new Classe("3CI - Informatique");
            dao(s,Classe.class).ajouter(c1); dao(s,Classe.class).ajouter(c2);
            Utilisateur u1=new Utilisateur("enseignant@ecole.test",MotDePasse.hacher("Prof2026!"),"ENSEIGNANT");
            Utilisateur u2=new Utilisateur("enseignant2@ecole.test",MotDePasse.hacher("Prof2026!"),"ENSEIGNANT");
            dao(s,Utilisateur.class).ajouter(u1); dao(s,Utilisateur.class).ajouter(u2);
            Enseignant ens1=new Enseignant("Amrani","Nadia","Développement web",u1);
            Enseignant ens2=new Enseignant("Benali","Youssef","Réseaux",u2);
            dao(s,Enseignant.class).ajouter(ens1); dao(s,Enseignant.class).ajouter(ens2);
            Utilisateur s1=new Utilisateur("etudiant@ecole.test",MotDePasse.hacher("Etud2026!"),"ETUDIANT");
            Utilisateur s2=new Utilisateur("etudiant2@ecole.test",MotDePasse.hacher("Etud2026!"),"ETUDIANT");
            Utilisateur s3=new Utilisateur("etudiant3@ecole.test",MotDePasse.hacher("Etud2026!"),"ETUDIANT");
            dao(s,Utilisateur.class).ajouter(s1); dao(s,Utilisateur.class).ajouter(s2); dao(s,Utilisateur.class).ajouter(s3);
            Etudiant e1=new Etudiant("El Mansouri","Lina",c1,s1);
            Etudiant e2=new Etudiant("Alaoui","Adam",c1,s2);
            Etudiant e3=new Etudiant("Rami","Inès",c2,s3);
            dao(s,Etudiant.class).ajouter(e1); dao(s,Etudiant.class).ajouter(e2); dao(s,Etudiant.class).ajouter(e3);
            Module m1=new Module("Java EE",3,ens1,c1), m2=new Module("Angular",2,ens1,c1), m3=new Module("Réseaux",2,ens2,c2);
            dao(s,Module.class).ajouter(m1); dao(s,Module.class).ajouter(m2); dao(s,Module.class).ajouter(m3);
            dao(s,Note.class).ajouter(new Note(16,e1,m1)); dao(s,Note.class).ajouter(new Note(14,e1,m2));
            dao(s,Note.class).ajouter(new Note(12.5,e2,m1)); dao(s,Note.class).ajouter(new Note(17,e3,m3));
            return null;
        });
    }
}
