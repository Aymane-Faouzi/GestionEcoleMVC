package securite;

import java.io.IOException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import metier.IMetier;

/** Filtre : protège les URLs de l'espace connecté avant d'entrer dans la Servlet. */
public class ProtectionFilter implements Filter {
    @Override public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        req.setCharacterEncoding("UTF-8");
        resp.setHeader("X-Content-Type-Options","nosniff");
        resp.setHeader("X-Frame-Options","DENY");
        resp.setHeader("Referrer-Policy","same-origin");
        resp.setHeader("Content-Security-Policy","default-src 'self'; style-src 'self'; script-src 'self'; form-action 'self'; frame-ancestors 'none'; base-uri 'self'");
        resp.setHeader("Cache-Control","no-store");

        HttpSession session = req.getSession(false);
        CompteConnecte compte = SessionUtil.compte(session);
        IMetier metier=(IMetier)req.getServletContext().getAttribute("metier");
        if (compte == null || metier == null || !metier.compteActif(compte)) {
            if (session != null) session.invalidate();
            resp.sendRedirect(req.getContextPath()+"/connexion"); return;
        }

        // POST doit provenir d'un formulaire appartenant à la session courante.
        if ("POST".equals(req.getMethod()) && !SessionUtil.valide(session,req.getParameter("csrf"))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN); return;
        }

        req.setAttribute("compte",compte);
        req.setAttribute("csrf", SessionUtil.jeton(session));
        chain.doFilter(req,resp);
    }
}
