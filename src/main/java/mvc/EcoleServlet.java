package mvc;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import metier.IMetier;
import securite.CompteConnecte;
import securite.SessionUtil;

/** Contrôleur MVC principal. GET prépare le Model, POST traite les formulaires. */
public class EcoleServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Set<String> PAGES = Set.of("accueil","classes","etudiants","enseignants","modules","notes","compte");
    private IMetier metier() { return (IMetier)getServletContext().getAttribute("metier"); }

    private String page(HttpServletRequest req) {
        String path=req.getPathInfo();
        return path==null || path.equals("/") ? "accueil" : path.substring(1);
    }
    private int id(String valeur) {
        if(valeur==null || valeur.isBlank()) return 0;
        try { int n=Integer.parseInt(valeur); if(n<0) throw new NumberFormatException(); return n; }
        catch(NumberFormatException ex) { throw new IllegalArgumentException("Identifiant invalide."); }
    }
    private void rediriger(HttpServletRequest req,HttpServletResponse resp,String page,int edit) throws IOException {
        resp.sendRedirect(req.getContextPath()+"/app/"+page+(edit>0?"?edit="+edit:""));
    }

    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp) throws ServletException,IOException {
        String page=page(req);
        if(!PAGES.contains(page)) { resp.sendError(404); return; }
        CompteConnecte compte=(CompteConnecte)req.getAttribute("compte");
        try {
            // Model : demander au service uniquement les données autorisées pour ce rôle.
            EcoleModel model=metier().charger(page,compte,id(req.getParameter("edit")));
            req.setAttribute("model",model);
            HttpSession session=req.getSession();
            req.setAttribute("flash",session.getAttribute("flash"));
            req.setAttribute("flashType",session.getAttribute("flashType"));
            session.removeAttribute("flash"); session.removeAttribute("flashType");
            // View : transmettre le Model à la JSP (aucun SQL dans la JSP).
            req.getRequestDispatcher("/WEB-INF/vues/ecole.jsp").forward(req,resp);
        } catch(SecurityException ex) { resp.sendError(403); }
        catch(IllegalArgumentException ex) {
            SessionUtil.flash(req.getSession(),ex.getMessage(),"erreur");
            // Éviter une boucle si le profil a disparu ; afficher une erreur explicite.
            if (req.getParameter("edit")==null) resp.sendError(400);
            else rediriger(req,resp,page,0);
        }
    }

    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp) throws ServletException,IOException {
        String page=page(req);
        CompteConnecte compte=(CompteConnecte)req.getAttribute("compte");
        if(page.equals("deconnexion")) {
            // Détruire la session : l'espace privé n'est plus accessible.
            req.getSession().invalidate(); resp.sendRedirect(req.getContextPath()+"/connexion"); return;
        }
        if(!PAGES.contains(page) || page.equals("accueil")) { resp.sendError(404); return; }
        HttpSession session=req.getSession();
        int edit=0;
        try {
            String action=req.getParameter("action");
            if(page.equals("compte")) {
                if(!"password".equals(action)) throw new IllegalArgumentException("Action inconnue.");
                String nouveau=req.getParameter("nouveau");
                if(nouveau==null || !nouveau.equals(req.getParameter("confirmation")))
                    throw new IllegalArgumentException("Les deux nouveaux mots de passe ne correspondent pas.");
                metier().changerMotDePasse(compte,req.getParameter("ancien"),nouveau);
                SessionUtil.flash(session,"Mot de passe modifié.","succes");
            } else if("supprimer".equals(action)) {
                int id=id(req.getParameter("id"));
                if(id<=0) throw new IllegalArgumentException("Identifiant invalide.");
                metier().supprimer(page,compte,id);
                SessionUtil.flash(session,"Suppression effectuée.","succes");
            } else if("enregistrer".equals(action)) {
                edit=id(req.getParameter("id"));
                // Transformer les champs HTTP en Map pour ne pas dépendre de Servlet dans le métier.
                Map<String,String> formulaire=new HashMap<>();
                req.getParameterMap().forEach((cle,valeurs)->{
                    if(valeurs.length>0) formulaire.put(cle,valeurs[0]);
                });
                metier().enregistrer(page,compte,formulaire);
                SessionUtil.flash(session,edit==0?"Ajout effectué.":"Modification enregistrée.","succes");
                edit=0;
            } else throw new IllegalArgumentException("Action inconnue.");
        } catch(SecurityException ex) { resp.sendError(403); return; }
        catch(IllegalArgumentException ex) { SessionUtil.flash(session,ex.getMessage(),"erreur"); }
        catch(RuntimeException ex) {
            getServletContext().log("Action non enregistrée",ex);
            SessionUtil.flash(session,"Impossible d'enregistrer l'opération. Vérifie les données et les relations.","erreur");
        }
        // PRG : une nouvelle requête GET, pour éviter un double envoi lors de l'actualisation.
        rediriger(req,resp,page,edit);
    }
}
