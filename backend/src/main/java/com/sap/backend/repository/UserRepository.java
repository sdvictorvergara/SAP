package com.sap.backend.repository;

import com.sap.backend.model.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {

    @PersistenceContext
    private EntityManager entitymanager;

    public Optional<User> findByEmail(String email) {
        return entitymanager.createQuery("select u from User u where u.email = :email order by u.id", User.class)
                .setParameter("email", email)
                .setMaxResults(1)
                .getResultStream()
                .findFirst();
    }

    public Optional<User> findByName(String name) {
        return entitymanager.createQuery("select u from User u where u.name = :name order by u.id", User.class)
                .setParameter("name", name)
                .setMaxResults(1)
                .getResultStream()
                .findFirst();
    }

    public User save(User user) {
        entitymanager.persist(user);
        return user;
    }

    public Optional<User> findById(Integer id) {
        return Optional.ofNullable(entitymanager.find(User.class, id));
    }

    public List<User> findAll() {
        return entitymanager.createQuery("select u from User u order by u.id", User.class).getResultList();
    }

    public void delete(User user) {
        entitymanager.remove(user);
    }

    public long countByRolId(Integer rolId) {
        return entitymanager.createQuery("select count(u) from User u where u.rol.id = :rolId", Long.class)
                .setParameter("rolId", rolId)
                .getSingleResult();
    }
}
