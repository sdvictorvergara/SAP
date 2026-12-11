package com.sap.backend.repository;

import com.sap.backend.model.ServiceItem;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class ServiceItemRepository {

    @PersistenceContext
    private EntityManager em;

    public List<ServiceItem> findAll() {
        return em.createQuery(
                "select s from ServiceItem s join fetch s.server order by s.id", ServiceItem.class)
                .getResultList();
    }

    public List<ServiceItem> findByServerId(Integer serverId) {
        return em.createQuery(
                "select s from ServiceItem s join fetch s.server sv where sv.id = :serverId order by s.id",
                ServiceItem.class)
                .setParameter("serverId", serverId)
                .getResultList();
    }

    public void deleteByServerId(Integer serverId) {
        em.createQuery("delete from ServiceItem s where s.server.id = :serverId")
                .setParameter("serverId", serverId)
                .executeUpdate();
    }

    public Optional<ServiceItem> findById(Integer id) {
        return Optional.ofNullable(em.find(ServiceItem.class, id));
    }

    public ServiceItem save(ServiceItem service) {
        if (service.getId() == null) {
            em.persist(service);
            return service;
        }
        return em.merge(service);
    }
}
