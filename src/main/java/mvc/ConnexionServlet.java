package mvc;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import metier.IMetier;
import securite.CompteConnecte;
import securite.SessionUtil;

/** Contrôleur de connexion : affiche la JSP ou vérifie les identifiants. */
public class ConnexionServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private void afficher(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setHeader("Cache-Control","no-store");
        resp.setHeader("Content-Security-Policy","default-src 'self'; style-src 'self'; script-src 'self'; form-action 'self'; frame-ancestors 'none'; base-uri 'self'");
        req.setAttribute("csrf",SessionUtil.jeton(req.getSession()));
        req.getRequestDispatcher("/WEB-INF/vues/connexion.jsp").forward(req,resp);
    }
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp) throws ServletException,IOException {
        if(SessionUtil.compte(req.getSession(false))!=null) {
            resp.sendRedirect(req.getContextPath()+"/app/accueil"); return;
        }
        afficher(req,resp);
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp) throws ServletException,IOException {
        req.setCharacterEncoding("UTF-8");
        if(!SessionUtil.valide(req.getSession(false),req.getParameter("csrf"))) {
            resp.sendError(403); return;
        }
        IMetier metier=(IMetier)getServletContext().getAttribute("metier");
        // Demander au métier de comparer le hash à celui du compte.
        CompteConnecte compte=metier.authentifier(req.getParameter("email"),req.getParameter("motDePasse"));
        if(compte==null) {
            req.setAttribute("erreur","Adresse email ou mot de passe incorrect.");
            req.setAttribute("email",req.getParameter("email"));
            afficher(req,resp); return;
        }
        // Changer l'identifiant de session après authentification.
        req.getSession(false).invalidate();
        HttpSession session=req.getSession(true);
        session.setAttribute("compte",compte);
        SessionUtil.jeton(session);
        resp.sendRedirect(req.getContextPath()+"/app/accueil");
    }
}
