package mvc;

import entities.Classe;
import entities.Enseignant;
import entities.Etudiant;
import entities.Module;
import entities.Note;
import java.util.List;

/**
 * Model transmis par la Servlet à la JSP, comme StudentModel du professeur.
 * Les entités représentent les données SQL ; ce model regroupe les données à afficher.
 */
public class EcoleModel {
    public String page;
    public String titre;
    public List<Classe> classes = List.of();
    public List<Etudiant> etudiants = List.of();
    public List<Enseignant> enseignants = List.of();
    public List<Module> modules = List.of();
    public List<Note> notes = List.of();
    public Etudiant profilEtudiant;
    public Enseignant profilEnseignant;
    public Object edition;
    public Double moyenne;
}
