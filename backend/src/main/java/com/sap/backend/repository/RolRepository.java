package com.sap.backend.repository;

import com.sap.backend.model.Rol;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class RolRepository {

    @PersistenceContext
    private EntityManager em;

    public List<Rol> findAll() {
        return em.createQuery("select r from Rol r order by r.id", Rol.class).getResultList();
    }

    public Optional<Rol> findByName(String name) {
        return em.createQuery("select r from Rol r where lower(r.rolName) = lower(:n) order by r.id", Rol.class)
                .setParameter("n", name).setMaxResults(1).getResultStream().findFirst();
    }

    public Rol save(Rol rol) {
        em.persist(rol);
        return rol;
    }

    public Optional<Rol> findById(Integer id) {
        return Optional.ofNullable(em.find(Rol.class, id));
    }

    public void delete(Rol rol) {
        em.remove(rol);
    }
}
