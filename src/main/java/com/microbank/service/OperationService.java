package com.microbank.service;

import com.microbank.model.Account;
import com.microbank.model.Operation;
import com.microbank.model.OperationType;
import com.microbank.model.User;
import com.microbank.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class OperationService {

    public void deposit(Long accountId, BigDecimal amount, String description, Long userId) {
        validatePositiveAmount(amount);

        EntityManager entityManager = JPAUtil.createEntityManager();
        try {
            entityManager.getTransaction().begin();

            Account account = findAccount(entityManager, accountId);
            User user = findUser(entityManager, userId);
            validateActiveAccount(account);

            account.setBalance(account.getBalance().add(amount));
            entityManager.persist(buildOperation(
                    account, user, OperationType.DEPOT, amount,
                    description, account.getBalance()));

            entityManager.getTransaction().commit();
        } catch (RuntimeException exception) {
            rollback(entityManager);
            throw exception;
        } finally {
            entityManager.close();
        }
    }

    public void withdraw(Long accountId, BigDecimal amount, String description, Long userId) {
        validatePositiveAmount(amount);

        EntityManager entityManager = JPAUtil.createEntityManager();
        try {
            entityManager.getTransaction().begin();

            Account account = findAccount(entityManager, accountId);
            User user = findUser(entityManager, userId);
            validateActiveAccount(account);
            validateSufficientBalance(account, amount);

            account.setBalance(account.getBalance().subtract(amount));
            entityManager.persist(buildOperation(
                    account, user, OperationType.RETRAIT, amount,
                    description, account.getBalance()));

            entityManager.getTransaction().commit();
        } catch (RuntimeException exception) {
            rollback(entityManager);
            throw exception;
        } finally {
            entityManager.close();
        }
    }

    public void transfer(Long sourceAccountId, Long destinationAccountId,
                         BigDecimal amount, String description, Long userId) {
        validatePositiveAmount(amount);

        if (sourceAccountId.equals(destinationAccountId)) {
            throw new IllegalArgumentException(
                    "Les comptes source et destination doivent être différents.");
        }

        EntityManager entityManager = JPAUtil.createEntityManager();
        try {
            entityManager.getTransaction().begin();

            Account source = findAccount(entityManager, sourceAccountId);
            Account destination = findAccount(entityManager, destinationAccountId);
            User user = findUser(entityManager, userId);

            validateActiveAccount(source);
            validateActiveAccount(destination);
            validateSufficientBalance(source, amount);

            source.setBalance(source.getBalance().subtract(amount));
            destination.setBalance(destination.getBalance().add(amount));

            entityManager.persist(buildOperation(
                    source, user, OperationType.VIREMENT_SORTANT, amount,
                    description, source.getBalance()));
            entityManager.persist(buildOperation(
                    destination, user, OperationType.VIREMENT_ENTRANT, amount,
                    description, destination.getBalance()));

            entityManager.getTransaction().commit();
        } catch (RuntimeException exception) {
            rollback(entityManager);
            throw exception;
        } finally {
            entityManager.close();
        }
    }

    private Account findAccount(EntityManager entityManager, Long accountId) {
        Account account = entityManager.find(Account.class, accountId);
        if (account == null) {
            throw new IllegalArgumentException("Compte introuvable.");
        }
        return account;
    }

    private User findUser(EntityManager entityManager, Long userId) {
        User user = entityManager.find(User.class, userId);
        if (user == null) {
            throw new IllegalArgumentException("Utilisateur introuvable.");
        }
        return user;
    }

    private void validatePositiveAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le montant doit être supérieur à zéro.");
        }
    }

    private void validateActiveAccount(Account account) {
        if (!"ACTIF".equals(account.getStatus())) {
            throw new IllegalArgumentException("Le compte n'est pas actif.");
        }
    }

    private void validateSufficientBalance(Account account, BigDecimal amount) {
        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Solde insuffisant.");
        }
    }

    private Operation buildOperation(Account account, User user,
                                     OperationType type, BigDecimal amount,
                                     String description, BigDecimal balanceAfter) {
        return Operation.builder()
                .reference("OP-" + UUID.randomUUID())
                .type(type)
                .amount(amount)
                .balanceAfter(balanceAfter)
                .operationDate(LocalDateTime.now())
                .description(description)
                .account(account)
                .performedBy(user)
                .build();
    }

    private void rollback(EntityManager entityManager) {
        if (entityManager.getTransaction().isActive()) {
            entityManager.getTransaction().rollback();
        }
    }
}
