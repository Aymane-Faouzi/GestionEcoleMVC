package test;

import dao.HibernateUtil;
import entities.Enseignant;
import entities.Horaire;
import entities.Module;
import metier.MetierImpl;
import metier.PlanningMetier;
import mvc.HorairesModel;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.*;
import securite.CompteConnecte;
import java.util.Map;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

/** Tests du planning sur une base H2 de test isolée. */
class PlanningMetierTest {
    private static SessionFactory factory;
    private static MetierImpl ecole;
    private static PlanningMetier planning;
    private static CompteConnecte admin,prof,prof2,etudiant;
    private static int ens,ens2,module,module2,classe;
    @BeforeAll static void init() {
        System.setProperty("ecole.db.url","jdbc:h2:mem:planning_test;MODE=MariaDB;DB_CLOSE_DELAY=-1");
        System.setProperty("ecole.db.driver","org.h2.Driver");
        System.setProperty("ecole.db.user","sa");
        System.setProperty("ecole.db.password","");
        System.setProperty("ecole.db.dialect","org.hibernate.dialect.H2Dialect");
        System.setProperty("ecole.db.ddl","create-drop");
        factory=HibernateUtil.creerFactory();
        ecole=new MetierImpl(factory);
        planning=new PlanningMetier(factory);
        ecole.initialiserDemo();
        admin=ecole.authentifier("admin@ecole.test","Admin2026!");
        prof=ecole.authentifier("enseignant@ecole.test","Prof2026!");
        prof2=ecole.authentifier("enseignant2@ecole.test","Prof2026!");
        etudiant=ecole.authentifier("etudiant@ecole.test","Etud2026!");
        HorairesModel p1=planning.charger(prof,0,0), p2=planning.charger(prof2,0,0);
        ens=p1.enseignant().getId(); ens2=p2.enseignant().getId();
        module=p1.modules().getFirst().getId(); module2=p2.modules().getFirst().getId();
        classe=p1.modules().getFirst().getClasse().getId();
    }
    @AfterAll static void fin() {
        if(factory!=null) factory.close();
        for(String p:new String[]{"url","driver","user","password","dialect","ddl"}) System.clearProperty("ecole.db."+p);
    }
    @BeforeEach void viderPlanning() {
        for(int id:new int[]{ens,ens2}) {
            for(Horaire h:planning.charger(admin,id,0).horaires()) planning.supprimer(admin,id,h.getId());
            planning.fixerLimite(admin,id,PlanningMetier.LIMITE_DEFAUT);
        }
    }
    @Test void saisieEtDuree() {
        assertEquals(480,PlanningMetier.minute("08:00"));
        assertEquals(600,PlanningMetier.limiteMinutes("10"));
        assertEquals(315,PlanningMetier.limiteMinutes("5,25"));
        assertThrows(IllegalArgumentException.class,()->PlanningMetier.minute("8:00"));
        assertThrows(IllegalArgumentException.class,()->PlanningMetier.minute("25:00"));
        assertThrows(IllegalArgumentException.class,()->PlanningMetier.limiteMinutes("NaN"));
        assertThrows(IllegalArgumentException.class,()->PlanningMetier.limiteMinutes("7.1"));
        assertThrows(IllegalArgumentException.class,()->planning.enregistrer(admin,ens,0,module,0,480,600));
        assertThrows(IllegalArgumentException.class,()->planning.enregistrer(admin,ens,0,module,1,600,480));
    }
    @Test void limiteEtEdition() {
        assertEquals(1200,planning.charger(prof,0,0).limite());
        planning.fixerLimite(admin,ens,180);
        planning.enregistrer(admin,ens,0,module,1,480,600);
        HorairesModel p=planning.charger(prof,0,0);
        assertEquals(120,p.planifie()); assertEquals(60,p.restant());
        assertThrows(IllegalArgumentException.class,()->planning.enregistrer(admin,ens,0,module,2,480,601));
        assertEquals(1,planning.charger(prof,0,0).horaires().size());
        assertThrows(IllegalArgumentException.class,()->planning.fixerLimite(admin,ens,105));
        int id=p.horaires().getFirst().getId();
        planning.enregistrer(admin,ens,id,module,1,480,660);
        assertEquals(180,planning.charger(prof,0,0).planifie());
        assertEquals(0,planning.charger(prof,0,0).restant());
        assertThrows(IllegalArgumentException.class,()->planning.enregistrer(admin,ens,id,module,1,480,661));
        planning.supprimer(admin,ens,id);
        assertEquals(0,planning.charger(prof,0,0).planifie());
    }
    @Test void conflitsEtRoles() {
        planning.enregistrer(admin,ens,0,module,1,480,600);
        assertThrows(IllegalArgumentException.class,()->planning.enregistrer(admin,ens,0,module,1,540,660));
        planning.enregistrer(admin,ens,0,module,1,600,660);
        assertEquals(2,planning.charger(prof,0,0).horaires().size());
        assertTrue(planning.charger(prof2,0,0).horaires().isEmpty());
        assertThrows(SecurityException.class,()->planning.charger(prof,ens2,0));
        assertThrows(SecurityException.class,()->planning.charger(etudiant,0,0));
        assertThrows(SecurityException.class,()->planning.enregistrer(prof,ens,0,module,2,480,600));
        assertThrows(SecurityException.class,()->planning.fixerLimite(prof,ens,900));
        assertThrows(IllegalArgumentException.class,()->planning.enregistrer(admin,ens,0,module2,2,480,600));
        // Un autre enseignant ne peut pas programmer la même classe au même moment.
        ecole.enregistrer("modules",admin,Map.of("nom","TP planning","classeId",String.valueOf(classe),
            "enseignantId",String.valueOf(ens2),"coefficient","1"));
        Module m=planning.charger(admin,ens2,0).modules().stream().filter(x->x.getNom().equals("TP planning")).findFirst().orElseThrow();
        try { assertThrows(IllegalArgumentException.class,()->planning.enregistrer(admin,ens2,0,m.getId(),1,540,600)); }
        finally { ecole.supprimer("modules",admin,m.getId()); }
    }
    @Test void coherenceAvecGestionDesModules() {
        planning.enregistrer(admin,ens,0,module,3,480,600);
        Module m=planning.charger(admin,ens,0).modules().stream().filter(x->x.getId()==module).findFirst().orElseThrow();
        assertThrows(IllegalArgumentException.class,()->ecole.enregistrer("modules",admin,Map.of(
            "id",String.valueOf(module),"nom",m.getNom(),"coefficient","2",
            "classeId",String.valueOf(m.getClasse().getId()),"enseignantId",String.valueOf(ens2))));
        assertThrows(IllegalArgumentException.class,()->ecole.supprimer("modules",admin,module));
        assertEquals(120,planning.charger(prof,0,0).planifie());
        assertTrue(planning.charger(prof2,0,0).horaires().isEmpty());
    }
    @Test void ajoutsConcurrentsNeDepassentPasLaLimite() throws Exception {
        planning.fixerLimite(admin,ens,120);
        try(ExecutorService pool=Executors.newFixedThreadPool(2)) {
            CountDownLatch depart=new CountDownLatch(1);
            Callable<Boolean> ajout1=()->{ depart.await(); try {planning.enregistrer(admin,ens,0,module,1,480,600);return true;} catch(IllegalArgumentException ex){return false;} };
            Callable<Boolean> ajout2=()->{ depart.await(); try {planning.enregistrer(admin,ens,0,module,2,480,600);return true;} catch(IllegalArgumentException ex){return false;} };
            Future<Boolean> a=pool.submit(ajout1),b=pool.submit(ajout2); depart.countDown();
            assertNotEquals(a.get(20,TimeUnit.SECONDS),b.get(20,TimeUnit.SECONDS));
        }
        assertEquals(120,planning.charger(prof,0,0).planifie());
        assertEquals(1,planning.charger(prof,0,0).horaires().size());
    }
}
