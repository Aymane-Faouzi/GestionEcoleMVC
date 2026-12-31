package mvc;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import metier.IMetier;
import securite.CompteConnecte;

/** Prépare les documents imprimables de l'étudiant connecté. */
public class DocumentsEtudiantServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        CompteConnecte compte = (CompteConnecte) req.getAttribute("compte");
        if (compte == null || !compte.etudiant()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String chemin = req.getServletPath();
        if (!"/app/releve".equals(chemin) && !"/app/attestation".equals(chemin)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        IMetier metier = (IMetier) getServletContext().getAttribute("metier");
        try {
            // L'identité provient uniquement de la session, jamais d'un ID HTTP.
            EcoleModel model = metier.charger("notes", compte, 0);
            LocalDate date = LocalDate.now(ZoneId.of("Africa/Casablanca"));
            req.setAttribute("model", model);
            req.setAttribute("attestation", "/app/attestation".equals(chemin));
            req.setAttribute("dateEdition", date.format(
                    DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.FRANCE)));
            req.setAttribute("annee", anneeScolaire(date));
            req.getRequestDispatcher("/WEB-INF/vues/documents-etudiant.jsp").forward(req, resp);
        } catch (SecurityException ex) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
        } catch (IllegalArgumentException ex) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    // Les inscriptions sont gérées par classe ; aucun historique d'année n'existe.
    // L'année affichée correspond donc à l'année scolaire courante (septembre-août).
    static String anneeScolaire(LocalDate date) {
        int debut = date.getMonthValue() >= 9 ? date.getYear() : date.getYear() - 1;
        return debut + " / " + (debut + 1);
    }
}

