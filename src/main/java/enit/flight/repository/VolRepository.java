package enit.flight.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.transaction.Transactional;

import enit.flight.domain.Vol;

@ApplicationScoped
@Transactional
public class VolRepository {

    @Inject
    EntityManager em;

    
    public List<Vol> findPage(int page, int size, String champTri, boolean croissant) {
        String ordre = croissant ? "asc" : "desc";
        return em.createQuery("from Vol v order by v." + champTri + " " + ordre + ", v.id", Vol.class)
                .setFirstResult(page * size)
                .setMaxResults(size)
                .getResultList();
    }

    public long count() {
        return em.createQuery("select count(v) from Vol v", Long.class).getSingleResult();
    }

    public Optional<Vol> findById(UUID id) {
        return Optional.ofNullable(em.find(Vol.class, id));
    }

    public boolean existsByNumeroVol(String numeroVol) {
        return em.createQuery("select count(v) from Vol v where v.numeroVol = :n", Long.class)
                .setParameter("n", numeroVol).getSingleResult() > 0;
    }

    public boolean existsByNumeroVolAndIdNot(String numeroVol, UUID id) {
        return em.createQuery("select count(v) from Vol v where v.numeroVol = :n and v.id <> :id", Long.class)
                .setParameter("n", numeroVol).setParameter("id", id).getSingleResult() > 0;
    }

    public Vol insert(Vol v) {
        em.persist(v);
        return v;
    }

    public Vol update(Vol v) {
        return em.merge(v);
    }

    public void delete(Vol v) {
        em.remove(em.contains(v) ? v : em.merge(v));
    }
}
