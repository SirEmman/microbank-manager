package com.microbank.dao;

import com.microbank.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.math.BigDecimal;

public class DashboardDAO {

    public long countClients() {
        return count("SELECT COUNT(c) FROM Client c");
    }

    public long countAccounts() {
        return count("SELECT COUNT(a) FROM Account a");
    }

    public long countOperations() {
        return count("SELECT COUNT(o) FROM Operation o");
    }

    public BigDecimal totalBalance() {
        EntityManager entityManager = JPAUtil.createEntityManager();
        try {
            BigDecimal result = entityManager.createQuery(
                            "SELECT COALESCE(SUM(a.balance), 0) FROM Account a",
                            BigDecimal.class)
                    .getSingleResult();
            return result == null ? BigDecimal.ZERO : result;
        } finally {
            entityManager.close();
        }
    }

    private long count(String query) {
        EntityManager entityManager = JPAUtil.createEntityManager();
        try {
            return entityManager.createQuery(query, Long.class).getSingleResult();
        } finally {
            entityManager.close();
        }
    }
}
