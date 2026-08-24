package com.microbank.dao;

import com.microbank.model.Operation;
import com.microbank.util.JPAUtil;
import com.microbank.model.OperationType;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OperationDAO {

    public List<Operation> findByAccountId(Long accountId, int page, int size) {
        EntityManager entityManager = JPAUtil.createEntityManager();

        try {
            return entityManager.createQuery(
                            "SELECT o FROM Operation o "
                                    + "WHERE o.account.id = :accountId "
                                    + "ORDER BY o.operationDate DESC",
                            Operation.class)
                    .setParameter("accountId", accountId)
                    .setFirstResult(page * size)
                    .setMaxResults(size)
                    .getResultList();
        } finally {
            entityManager.close();
        }
    }

    public long countByAccountId(Long accountId) {
        EntityManager entityManager = JPAUtil.createEntityManager();

        try {
            return entityManager.createQuery(
                            "SELECT COUNT(o) FROM Operation o "
                                    + "WHERE o.account.id = :accountId",
                            Long.class)
                    .setParameter("accountId", accountId)
                    .getSingleResult();
        } finally {
            entityManager.close();
        }
    }

    public void save(Operation operation) {
        EntityManager entityManager = JPAUtil.createEntityManager();

        try {
            entityManager.getTransaction().begin();
            entityManager.persist(operation);
            entityManager.getTransaction().commit();
        } catch (RuntimeException exception) {
            rollback(entityManager);
            throw exception;
        } finally {
            entityManager.close();
        }
    }

    public List<Operation> findFiltered(Long accountId,
                                        OperationType type,
                                        LocalDateTime from,
                                        LocalDateTime to,
                                        BigDecimal minAmount,
                                        BigDecimal maxAmount,
                                        int page,
                                        int size) {
        EntityManager entityManager = JPAUtil.createEntityManager();

        try {
            StringBuilder jpql = new StringBuilder(
                    "SELECT o FROM Operation o WHERE o.account.id = :accountId");

            if (type != null) {
                jpql.append(" AND o.type = :type");
            }
            if (from != null) {
                jpql.append(" AND o.operationDate >= :from");
            }
            if (to != null) {
                jpql.append(" AND o.operationDate <= :to");
            }
            if (minAmount != null) {
                jpql.append(" AND o.amount >= :minAmount");
            }
            if (maxAmount != null) {
                jpql.append(" AND o.amount <= :maxAmount");
            }

            jpql.append(" ORDER BY o.operationDate DESC");

            var query = entityManager.createQuery(jpql.toString(), Operation.class)
                    .setParameter("accountId", accountId)
                    .setFirstResult(page * size)
                    .setMaxResults(size);

            if (type != null) query.setParameter("type", type);
            if (from != null) query.setParameter("from", from);
            if (to != null) query.setParameter("to", to);
            if (minAmount != null) query.setParameter("minAmount", minAmount);
            if (maxAmount != null) query.setParameter("maxAmount", maxAmount);

            return query.getResultList();
        } finally {
            entityManager.close();
        }
    }

    public long countFiltered(Long accountId,
                            OperationType type,
                            LocalDateTime from,
                            LocalDateTime to,
                            BigDecimal minAmount,
                            BigDecimal maxAmount) {
        EntityManager entityManager = JPAUtil.createEntityManager();

        try {
            StringBuilder jpql = new StringBuilder(
                    "SELECT COUNT(o) FROM Operation o WHERE o.account.id = :accountId");

            if (type != null) jpql.append(" AND o.type = :type");
            if (from != null) jpql.append(" AND o.operationDate >= :from");
            if (to != null) jpql.append(" AND o.operationDate <= :to");
            if (minAmount != null) jpql.append(" AND o.amount >= :minAmount");
            if (maxAmount != null) jpql.append(" AND o.amount <= :maxAmount");

            var query = entityManager.createQuery(jpql.toString(), Long.class)
                    .setParameter("accountId", accountId);

            if (type != null) query.setParameter("type", type);
            if (from != null) query.setParameter("from", from);
            if (to != null) query.setParameter("to", to);
            if (minAmount != null) query.setParameter("minAmount", minAmount);
            if (maxAmount != null) query.setParameter("maxAmount", maxAmount);

            return query.getSingleResult();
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
