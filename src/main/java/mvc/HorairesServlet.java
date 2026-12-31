package mvc;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import metier.PlanningMetier;
import securite.CompteConnecte;
import securite.SessionUtil;

/** Contrôleur de l'emploi du temps, protégé par le filtre /app/*. */
public class HorairesServlet extends HttpServlet {
    private static final long serialVersionUID=1L;
    private PlanningMetier service() { return new PlanningMetier(); }
    private int id(String valeur) {
        if(valeur==null || valeur.isBlank()) return 0;
        try { int n=Integer.parseInt(valeur); if(n>=0) return n; }
        catch(NumberFormatException ignored) {}
        throw new IllegalArgumentException("Identifiant invalide.");
    }
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp) throws ServletException,IOException {
        CompteConnecte compte=(CompteConnecte)req.getAttribute("compte");
        try {
            HorairesModel m=service().charger(compte,id(req.getParameter("enseignantId")),id(req.getParameter("edit")));
            req.setAttribute("planning",m);
            HttpSession s=req.getSession();
            req.setAttribute("flash",s.getAttribute("flash"));
            req.setAttribute("flashType",s.getAttribute("flashType"));
            s.removeAttribute("flash"); s.removeAttribute("flashType");
            req.getRequestDispatcher("/WEB-INF/vues/horaires.jsp").forward(req,resp);
        } catch(SecurityException ex) { resp.sendError(403); }
        catch(IllegalArgumentException ex) { resp.sendError(400); }
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp) throws IOException {
        CompteConnecte compte=(CompteConnecte)req.getAttribute("compte");
        if(compte==null || !compte.admin()) { resp.sendError(403); return; }
        HttpSession session=req.getSession();
        int ens=0,edit=0;
        try {
            ens=id(req.getParameter("enseignantId"));
            String action=req.getParameter("action");
            if("limite".equals(action)) {
                service().fixerLimite(compte,ens,PlanningMetier.limiteMinutes(req.getParameter("limite")));
                SessionUtil.flash(session,"Limite hebdomadaire enregistrée.","succes");
            } else if("enregistrer".equals(action)) {
                edit=id(req.getParameter("id"));
                service().enregistrer(compte,ens,edit,id(req.getParameter("moduleId")),id(req.getParameter("jour")),
                    PlanningMetier.minute(req.getParameter("debut")),PlanningMetier.minute(req.getParameter("fin")));
                SessionUtil.flash(session,edit>0?"Créneau modifié.":"Créneau ajouté.","succes");
                edit=0;
            } else if("supprimer".equals(action)) {
                service().supprimer(compte,ens,id(req.getParameter("id")));
                SessionUtil.flash(session,"Créneau supprimé.","succes");
            } else throw new IllegalArgumentException("Action inconnue.");
        } catch(SecurityException ex) { resp.sendError(403); return; }
        catch(IllegalArgumentException ex) { SessionUtil.flash(session,ex.getMessage(),"erreur"); }
        catch(RuntimeException ex) {
            getServletContext().log("Planning non enregistré",ex);
            SessionUtil.flash(session,"Impossible d'enregistrer le planning.","erreur");
        }
        resp.sendRedirect(req.getContextPath()+"/app/horaires"+(ens>0?"?enseignantId="+ens+(edit>0?"&edit="+edit:""):""));
    }
}
