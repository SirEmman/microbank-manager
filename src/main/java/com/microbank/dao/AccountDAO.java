package com.microbank.dao;

import com.microbank.model.Account;
import com.microbank.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class AccountDAO {

    public List<Account> findAll() {
        EntityManager entityManager = JPAUtil.createEntityManager();

        try {
            return entityManager.createQuery(
                            "SELECT a FROM Account a "
                                    + "JOIN FETCH a.client "
                                    + "ORDER BY a.id DESC",
                            Account.class)
                    .getResultList();
        } finally {
            entityManager.close();
        }
    }

    public List<Account> findByClientId(Long clientId) {
        EntityManager entityManager = JPAUtil.createEntityManager();

        try {
            return entityManager.createQuery(
                            "SELECT a FROM Account a "
                                    + "WHERE a.client.id = :clientId "
                                    + "ORDER BY a.id DESC",
                            Account.class)
                    .setParameter("clientId", clientId)
                    .getResultList();
        } finally {
            entityManager.close();
        }
    }

    public Account findById(Long id) {
        EntityManager entityManager = JPAUtil.createEntityManager();

        try {
            return entityManager.createQuery(
                            "SELECT a FROM Account a "
                                    + "JOIN FETCH a.client "
                                    + "WHERE a.id = :id",
                            Account.class)
                    .setParameter("id", id)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);
        } finally {
            entityManager.close();
        }
    }

    public Account findByAccountNumber(String accountNumber) {
        EntityManager entityManager = JPAUtil.createEntityManager();

        try {
            return entityManager.createQuery(
                            "SELECT a FROM Account a WHERE a.accountNumber = :accountNumber",
                            Account.class)
                    .setParameter("accountNumber", accountNumber)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);
        } finally {
            entityManager.close();
        }
    }

    public void save(Account account) {
        EntityManager entityManager = JPAUtil.createEntityManager();

        try {
            entityManager.getTransaction().begin();
            entityManager.persist(account);
            entityManager.getTransaction().commit();
        } catch (RuntimeException exception) {
            rollback(entityManager);
            throw exception;
        } finally {
            entityManager.close();
        }
    }

    public long countByClientId(Long clientId) {
        EntityManager entityManager = JPAUtil.createEntityManager();

        try {
            return entityManager.createQuery(
                            "SELECT COUNT(a) FROM Account a WHERE a.client.id = :clientId",
                            Long.class)
                    .setParameter("clientId", clientId)
                    .getSingleResult();
        } finally {
            entityManager.close();
        }
    }

    public Account findDetailsById(Long id) {
        EntityManager entityManager = JPAUtil.createEntityManager();

        try {
            return entityManager.createQuery(
                            "SELECT DISTINCT a FROM Account a "
                                    + "JOIN FETCH a.client "
                                    + "LEFT JOIN FETCH a.operations "
                                    + "WHERE a.id = :id",
                            Account.class)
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
