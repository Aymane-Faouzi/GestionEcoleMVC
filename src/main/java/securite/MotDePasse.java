package securite;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Hachage PBKDF2 avec sel aléatoire. Aucun mot de passe en clair dans la base. */
public final class MotDePasse {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int ITER = 600_000;
    private MotDePasse() {}

    public static String hacher(String password) {
        if (password == null || password.length() < 8 || password.length() > 200)
            throw new IllegalArgumentException("Le mot de passe doit avoir entre 8 et 200 caractères.");
        byte[] sel = new byte[16]; RANDOM.nextBytes(sel);
        return "pbkdf2$" + ITER + "$" + Base64.getEncoder().encodeToString(sel) + "$"
                + Base64.getEncoder().encodeToString(deriver(password, sel, ITER));
    }

    public static boolean verifier(String password, String encoded) {
        if (password == null || password.length() > 200 || encoded == null) return false;
        try {
            String[] parts = encoded.split("\\$");
            if (parts.length != 4 || !parts[0].equals("pbkdf2")) return false;
            int iterations = Integer.parseInt(parts[1]);
            if (iterations < 100_000 || iterations > 2_000_000) return false;
            byte[] sel = Base64.getDecoder().decode(parts[2]);
            byte[] expected = Base64.getDecoder().decode(parts[3]);
            return MessageDigest.isEqual(expected, deriver(password, sel, iterations));
        } catch (IllegalArgumentException ex) { return false; }
    }

    private static byte[] deriver(String password, byte[] sel, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), sel, iterations, 256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch (Exception ex) { throw new IllegalStateException("Impossible de sécuriser le mot de passe", ex); }
        finally { spec.clearPassword(); }
    }
}
