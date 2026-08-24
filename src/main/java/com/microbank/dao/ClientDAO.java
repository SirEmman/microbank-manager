package com.microbank.dao;

import com.microbank.model.Client;
import com.microbank.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class ClientDAO {

    public List<Client> findPage(String search, int page, int size) {
        EntityManager entityManager = JPAUtil.createEntityManager();

        try {
            String normalizedSearch = search == null ? "" : search.trim().toLowerCase();

            return entityManager.createQuery(
                            "SELECT c FROM Client c "
                                    + "WHERE LOWER(c.firstName) LIKE :search "
                                    + "OR LOWER(c.lastName) LIKE :search "
                                    + "OR LOWER(c.phone) LIKE :search "
                                    + "OR LOWER(c.identityNumber) LIKE :search "
                                    + "ORDER BY c.id DESC",
                            Client.class)
                    .setParameter("search", "%" + normalizedSearch + "%")
                    .setFirstResult(page * size)
                    .setMaxResults(size)
                    .getResultList();
        } finally {
            entityManager.close();
        }
    }

    public long count(String search) {
        EntityManager entityManager = JPAUtil.createEntityManager();

        try {
            String normalizedSearch = search == null ? "" : search.trim().toLowerCase();

            return entityManager.createQuery(
                            "SELECT COUNT(c) FROM Client c "
                                    + "WHERE LOWER(c.firstName) LIKE :search "
                                    + "OR LOWER(c.lastName) LIKE :search "
                                    + "OR LOWER(c.phone) LIKE :search "
                                    + "OR LOWER(c.identityNumber) LIKE :search",
                            Long.class)
                    .setParameter("search", "%" + normalizedSearch + "%")
                    .getSingleResult();
        } finally {
            entityManager.close();
        }
    }

    public Client findById(Long id) {
        EntityManager entityManager = JPAUtil.createEntityManager();

        try {
            return entityManager.find(Client.class, id);
        } finally {
            entityManager.close();
        }
    }

    public void save(Client client) {
        EntityManager entityManager = JPAUtil.createEntityManager();

        try {
            entityManager.getTransaction().begin();
            entityManager.persist(client);
            entityManager.getTransaction().commit();
        } catch (RuntimeException exception) {
            rollback(entityManager);
            throw exception;
        } finally {
            entityManager.close();
        }
    }

    public void update(Client client) {
        EntityManager entityManager = JPAUtil.createEntityManager();

        try {
            entityManager.getTransaction().begin();
            entityManager.merge(client);
            entityManager.getTransaction().commit();
        } catch (RuntimeException exception) {
            rollback(entityManager);
            throw exception;
        } finally {
            entityManager.close();
        }
    }

    public void delete(Long id) {
        EntityManager entityManager = JPAUtil.createEntityManager();

        try {
            entityManager.getTransaction().begin();
            Client client = entityManager.find(Client.class, id);
            if (client != null) {
                entityManager.remove(client);
            }
            entityManager.getTransaction().commit();
        } catch (RuntimeException exception) {
            rollback(entityManager);
            throw exception;
        } finally {
            entityManager.close();
        }
    }

    public Client findDetailsById(Long id) {
        EntityManager entityManager = JPAUtil.createEntityManager();

        try {
            return entityManager.createQuery(
                            "SELECT DISTINCT c FROM Client c "
                                    + "LEFT JOIN FETCH c.accounts "
                                    + "WHERE c.id = :id",
                            Client.class)
                    .setParameter("id", id)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);
        } finally {
            entityManager.close();
        }
    }

    private void rollback(EntityManager entityManager) {
        if (entityManager.getTransaction().isActive()) {
            entityManager.getTransaction().rollback();
        }
    }
}
