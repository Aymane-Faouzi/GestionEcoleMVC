package test;

import dao.HibernateUtil;
import entities.*;
import metier.MetierImpl;
import mvc.EcoleModel;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.*;
import securite.CompteConnecte;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

/** Tests automatisés du métier avec Hibernate et une base H2 en mémoire. */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class MetierImplTest {
    static SessionFactory factory;
    static MetierImpl metier;
    static CompteConnecte admin, prof, etudiant;
    @BeforeAll static void init() {
        System.setProperty("ecole.db.url","jdbc:h2:mem:ecole_test;MODE=MariaDB;DB_CLOSE_DELAY=-1");
        System.setProperty("ecole.db.driver","org.h2.Driver");
        System.setProperty("ecole.db.user","sa");
        System.setProperty("ecole.db.password","");
        System.setProperty("ecole.db.dialect","org.hibernate.dialect.H2Dialect");
        System.setProperty("ecole.db.ddl","create-drop");
        factory=HibernateUtil.creerFactory();
        metier=new MetierImpl(factory);
        metier.initialiserDemo();
        metier.initialiserDemo(); // Ne doit pas dupliquer les données de démonstration.
        admin=metier.authentifier("admin@ecole.test","Admin2026!");
        prof=metier.authentifier("enseignant@ecole.test","Prof2026!");
        etudiant=metier.authentifier("etudiant@ecole.test","Etud2026!");
    }
    @AfterAll static void fin() {
        if(factory!=null) factory.close();
        for(String p:new String[]{"url","driver","user","password","dialect","ddl"}) System.clearProperty("ecole.db."+p);
    }
    @Test @Order(1) void connexionEtRoles() {
        assertTrue(admin.admin()); assertTrue(prof.enseignant()); assertTrue(etudiant.etudiant());
        assertNull(metier.authentifier("admin@ecole.test","incorrect"));
        assertThrows(SecurityException.class,()->metier.charger("enseignants",etudiant,0));
        assertThrows(SecurityException.class,()->metier.enregistrer("classes",prof,Map.of("nom","Interdit")));
    }
    @Test @Order(2) void modelEtMoyenne() {
        EcoleModel a=metier.charger("accueil",admin,0), p=metier.charger("accueil",prof,0), e=metier.charger("accueil",etudiant,0);
        assertEquals(3,a.etudiants.size()); assertEquals(2,a.classes.size());
        assertEquals(2,p.modules.size()); assertEquals(2,p.etudiants.size());
        assertEquals(2,e.notes.size()); assertEquals(15.2,e.moyenne,0.0001);
        assertTrue(e.notes.stream().allMatch(n->n.getEtudiant().getUtilisateur().getId()==etudiant.id()));
    }
    @Test @Order(3) void classeCrud() {
        metier.enregistrer("classes",admin,Map.of("nom","Classe test"));
        Classe c=metier.charger("classes",admin,0).classes.stream().filter(x->x.getNom().equals("Classe test")).findFirst().orElseThrow();
        assertThrows(IllegalArgumentException.class,()->metier.enregistrer("classes",admin,Map.of("nom","Classe test")));
        metier.enregistrer("classes",admin,Map.of("id",String.valueOf(c.getId()),"nom","Classe modifiée"));
        assertEquals("Classe modifiée",((Classe)metier.charger("classes",admin,c.getId()).edition).getNom());
        metier.supprimer("classes",admin,c.getId());
        assertEquals(2,metier.charger("classes",admin,0).classes.size());
    }
    @Test @Order(4) void etudiantEnseignantModuleEtNotes() {
        EcoleModel a=metier.charger("accueil",admin,0);
        int classeId=a.classes.getFirst().getId();
        metier.enregistrer("enseignants",admin,Map.of("nom","Test","prenom","Prof","specialite","Java","email","testprof@ecole.test","motDePasse","Test1234!"));
        Enseignant p=metier.charger("enseignants",admin,0).enseignants.stream().filter(x->x.getNom().equals("Test")).findFirst().orElseThrow();
        metier.enregistrer("etudiants",admin,Map.of("nom","Test","prenom","Élève","classeId",String.valueOf(classeId),"email","testeleve@ecole.test","motDePasse","Test1234!"));
        Etudiant e=metier.charger("etudiants",admin,0).etudiants.stream().filter(x->x.getNom().equals("Test")).findFirst().orElseThrow();
        // Modifier sans réinitialiser le mot de passe.
        metier.enregistrer("enseignants",admin,Map.of("id",String.valueOf(p.getId()),"nom","Test","prenom","Prof","specialite","JEE","email","testprof@ecole.test"));
        metier.enregistrer("etudiants",admin,Map.of("id",String.valueOf(e.getId()),"nom","Test","prenom","Élève modifié","classeId",String.valueOf(classeId),"email","testeleve@ecole.test"));
        assertNotNull(metier.authentifier("testeleve@ecole.test","Test1234!"));
        metier.enregistrer("modules",admin,Map.of("nom","Module test","classeId",String.valueOf(classeId),"enseignantId",String.valueOf(p.getId()),"coefficient","2"));
        entities.Module m=metier.charger("modules",admin,0).modules.stream().filter(x->x.getNom().equals("Module test")).findFirst().orElseThrow();
        metier.enregistrer("modules",admin,Map.of("id",String.valueOf(m.getId()),"nom","Module test","classeId",String.valueOf(classeId),"enseignantId",String.valueOf(p.getId()),"coefficient","3"));
        Map<String,String> f=Map.of("valeur","15","moduleId",String.valueOf(m.getId()),"etudiantId",String.valueOf(e.getId()));
        assertThrows(SecurityException.class,()->metier.enregistrer("notes",prof,f));
        CompteConnecte nouveauProf=metier.authentifier("testprof@ecole.test","Test1234!");
        metier.enregistrer("notes",nouveauProf,f);
        Note n=metier.charger("notes",nouveauProf,0).notes.getFirst();
        assertEquals(15,n.getValeur());
        assertThrows(IllegalArgumentException.class,()->metier.enregistrer("notes",nouveauProf,f));
        assertThrows(IllegalArgumentException.class,()->metier.supprimer("modules",admin,m.getId()));
        metier.enregistrer("notes",nouveauProf,Map.of("id",String.valueOf(n.getId()),"valeur","18","moduleId",String.valueOf(m.getId()),"etudiantId",String.valueOf(e.getId())));
        assertEquals(18,metier.charger("notes",nouveauProf,0).notes.getFirst().getValeur());
        metier.supprimer("notes",nouveauProf,n.getId());
        metier.supprimer("modules",admin,m.getId());
        metier.supprimer("etudiants",admin,e.getId());
        metier.supprimer("enseignants",admin,p.getId());
        assertNull(metier.authentifier("testeleve@ecole.test","Test1234!"));
    }
    @Test @Order(5) void changerMotDePasse() {
        metier.changerMotDePasse(etudiant,"Etud2026!","Nouveau2026!");
        assertNotNull(metier.authentifier("etudiant@ecole.test","Nouveau2026!"));
        assertNull(metier.authentifier("etudiant@ecole.test","Etud2026!"));
    }
}
