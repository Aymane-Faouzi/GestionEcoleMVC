package securite;

import java.io.Serializable;

/** Objet de session : identifiant, adresse et rôle uniquement, aucun hash. */
public record CompteConnecte(int id, String email, String role) implements Serializable {
    public boolean admin() { return "ADMIN".equals(role); }
    public boolean enseignant() { return "ENSEIGNANT".equals(role); }
    public boolean etudiant() { return "ETUDIANT".equals(role); }
}
