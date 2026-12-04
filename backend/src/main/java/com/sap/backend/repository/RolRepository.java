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

    public Optional<Rol> findById(Integer id) {
        return Optional.ofNullable(em.find(Rol.class, id));
    }
}