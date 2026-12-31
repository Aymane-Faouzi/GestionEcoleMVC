package securite;

import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

/** Outils de session et protection des formulaires contre les requêtes forgées (CSRF). */
public final class SessionUtil {
    private SessionUtil() {}
    public static String jeton(HttpSession session) {
        String token = (String) session.getAttribute("csrf");
        if (token == null) { token = UUID.randomUUID().toString(); session.setAttribute("csrf",token); }
        return token;
    }
    public static boolean valide(HttpSession session,String fourni) {
        if (session == null || fourni == null) return false;
        String attendu = (String)session.getAttribute("csrf");
        return attendu != null && MessageDigest.isEqual(attendu.getBytes(StandardCharsets.UTF_8), fourni.getBytes(StandardCharsets.UTF_8));
    }
    public static CompteConnecte compte(HttpSession session) {
        return session == null ? null : (CompteConnecte)session.getAttribute("compte");
    }
    // Message conservé pour une seule redirection (Post/Redirect/Get).
    public static void flash(HttpSession session, String message, String type) {
        session.setAttribute("flash",message); session.setAttribute("flashType",type);
    }
}
