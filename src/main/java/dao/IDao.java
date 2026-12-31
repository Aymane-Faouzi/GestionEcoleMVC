package dao;

import java.util.List;
import java.util.Map;

/** Contrat CRUD générique : on évite de réécrire les mêmes méthodes six fois. */
public interface IDao<T> {
    void ajouter(T objet);
    T consulter(int id);
    List<T> lister();
    T modifier(T objet);
    void supprimer(T objet);
    List<T> rechercher(String hql, Map<String, Object> params);
    long compter(String hql, Map<String, Object> params);
}
