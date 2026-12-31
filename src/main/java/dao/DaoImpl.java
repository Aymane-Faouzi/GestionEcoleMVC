package dao;

import java.util.List;
import java.util.Map;
import org.hibernate.Session;
import org.hibernate.query.Query;

/** Code Hibernate. La transaction est gérée dans le métier. */
public class DaoImpl<T> implements IDao<T> {
    private final Session session;
    private final Class<T> type;

    public DaoImpl(Session session, Class<T> type) {
        this.session = session;
        this.type = type;
    }

    @Override public void ajouter(T objet) { session.persist(objet); }
    @Override public T consulter(int id) { return session.get(type, id); }
    @Override public List<T> lister() {
        return session.createQuery("from " + type.getSimpleName() + " order by id", type).getResultList();
    }
    @Override public T modifier(T objet) { return session.merge(objet); }
    @Override public void supprimer(T objet) { session.remove(objet); }

    @Override public List<T> rechercher(String hql, Map<String, Object> params) {
        Query<T> query = session.createQuery(hql, type);
        // Les paramètres restent séparés du texte HQL (pas de concaténation des saisies).
        params.forEach(query::setParameter);
        return query.getResultList();
    }
    @Override public long compter(String hql, Map<String, Object> params) {
        Query<Long> query = session.createQuery(hql, Long.class);
        params.forEach(query::setParameter);
        return query.getSingleResult();
    }
}
