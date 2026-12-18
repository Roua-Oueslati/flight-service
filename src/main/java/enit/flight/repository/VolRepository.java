package enit.flight.repository;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import javax.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import javax.persistence.TypedQuery;

import enit.flight.domain.Vol;

@ApplicationScoped
@Transactional
public class VolRepository {

    @Inject
    EntityManager em;

    
    public List<Vol> findPage(LocalDateTime debut, LocalDateTime fin, int page, int size, String champTri, boolean croissant) {
        StringBuilder jpql = new StringBuilder("from Vol v where 1 = 1");
        Map<String, Object> params = new HashMap<>();
        if (debut != null) {
            jpql.append(" and v.dateDepart >= :debut and v.dateDepart < :fin");
            params.put("debut", debut);
            params.put("fin", fin);
        }
        jpql.append(" order by v.").append(champTri).append(croissant ? " asc" : " desc").append(", v.id");

        TypedQuery<Vol> q = em.createQuery(jpql.toString(), Vol.class);
        params.forEach(q::setParameter);
        return q.setFirstResult(page * size).setMaxResults(size).getResultList();
    }

    public long count(LocalDateTime debut, LocalDateTime fin) {
        StringBuilder jpql = new StringBuilder("select count(v) from Vol v where 1 = 1");
        Map<String, Object> params = new HashMap<>();
        if (debut != null) {
            jpql.append(" and v.dateDepart >= :debut and v.dateDepart < :fin");
            params.put("debut", debut);
            params.put("fin", fin);
        }
        TypedQuery<Long> q = em.createQuery(jpql.toString(), Long.class);
        params.forEach(q::setParameter);
        return q.getSingleResult();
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
