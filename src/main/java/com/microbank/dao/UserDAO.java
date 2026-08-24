package com.microbank.dao;

import com.microbank.model.User;
import com.microbank.model.UserStatus;
import com.microbank.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class UserDAO {

    public User findByLogin(String login) {
        EntityManager entityManager = JPAUtil.createEntityManager();

        try {
            return entityManager.createQuery(
                            "SELECT u FROM User u WHERE u.login = :login",
                            User.class)
                    .setParameter("login", login)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);
        } finally {
            entityManager.close();
        }
    }

    public void save(User user) {
        EntityManager entityManager = JPAUtil.createEntityManager();

        try {
            entityManager.getTransaction().begin();
            entityManager.persist(user);
            entityManager.getTransaction().commit();
        } catch (RuntimeException exception) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            throw exception;
        } finally {
            entityManager.close();
        }
    }

    public List<User> findAll() {
        EntityManager entityManager = JPAUtil.createEntityManager();

        try {
            return entityManager.createQuery(
                            "SELECT u FROM User u ORDER BY u.id DESC",
                            User.class)
                    .getResultList();
        } finally {
            entityManager.close();
        }
    }

    public void updateStatus(Long id, UserStatus status) {
        EntityManager entityManager = JPAUtil.createEntityManager();

        try {
            entityManager.getTransaction().begin();
            User user = entityManager.find(User.class, id);

            if (user == null) {
                throw new IllegalArgumentException("Utilisateur introuvable.");
            }

            user.setStatus(status);
            entityManager.getTransaction().commit();
        } catch (RuntimeException exception) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            throw exception;
        } finally {
            entityManager.close();
        }
    }
}
