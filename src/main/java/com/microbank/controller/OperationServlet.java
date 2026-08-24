package com.microbank.controller;

import com.microbank.dao.AccountDAO;
import com.microbank.dao.OperationDAO;
import com.microbank.model.Account;
import com.microbank.model.Operation;
import com.microbank.model.OperationType;
import com.microbank.model.User;
import com.microbank.service.OperationService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@WebServlet("/operations" )
public class OperationServlet extends HttpServlet {

    private static final int PAGE_SIZE = 10;
    private final AccountDAO accountDAO = new AccountDAO();
    private final OperationDAO operationDAO = new OperationDAO();
    private final OperationService operationService = new OperationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Account> accounts = accountDAO.findAll();
        request.setAttribute("accounts", accounts);

        String accountIdParameter = request.getParameter("accountId");

        if (accountIdParameter != null && !accountIdParameter.isBlank()) {
            try {
                Long accountId = Long.parseLong(accountIdParameter);
                int page = parsePage(request.getParameter("page"));
                OperationType type = parseType(request.getParameter("type"));
                LocalDateTime from = parseStartDate(request.getParameter("from"));
                LocalDateTime to = parseEndDate(request.getParameter("to"));
                BigDecimal minAmount = parseAmount(request.getParameter("minAmount"));
                BigDecimal maxAmount = parseAmount(request.getParameter("maxAmount"));

                List<Operation> operations = operationDAO.findFiltered(
                        accountId, type, from, to, minAmount, maxAmount, page, PAGE_SIZE);
                long total = operationDAO.countFiltered(
                        accountId, type, from, to, minAmount, maxAmount);
                int totalPages = (int) Math.ceil((double) total / PAGE_SIZE);

                request.setAttribute("operations", operations);
                request.setAttribute("selectedAccountId", accountId);
                request.setAttribute("currentPage", page);
                request.setAttribute("totalPages", totalPages);
                request.setAttribute("selectedType", request.getParameter("type"));
                request.setAttribute("from", request.getParameter("from"));
                request.setAttribute("to", request.getParameter("to"));
                request.setAttribute("minAmount", request.getParameter("minAmount"));
                request.setAttribute("maxAmount", request.getParameter("maxAmount"));
            } catch (NumberFormatException exception) {
                request.setAttribute("error", "Identifiant de compte invalide.");
            }
        }

        Object success = request.getSession().getAttribute("success");
        if (success != null) {
            request.setAttribute("success", success);
            request.getSession().removeAttribute("success");
        }

        request.getRequestDispatcher("/WEB-INF/views/operations/form.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        try {
            String action = request.getParameter("action");
            BigDecimal amount = new BigDecimal(request.getParameter("amount"));
            String description = request.getParameter("description");
            User currentUser = (User) request.getSession().getAttribute("currentUser");

            if ("deposit".equals(action)) {
                Long accountId = Long.parseLong(request.getParameter("accountId"));
                operationService.deposit(accountId, amount, description, currentUser.getId());
            } else if ("withdraw".equals(action)) {
                Long accountId = Long.parseLong(request.getParameter("accountId"));
                operationService.withdraw(accountId, amount, description, currentUser.getId());
            } else if ("transfer".equals(action)) {
                Long sourceAccountId = Long.parseLong(request.getParameter("sourceAccountId"));
                Long destinationAccountId = Long.parseLong(request.getParameter("destinationAccountId"));
                operationService.transfer(sourceAccountId, destinationAccountId,
                        amount, description, currentUser.getId());
            } else {
                throw new IllegalArgumentException("Type d'opération inconnu.");
            }

            String successMessage = switch (action) {
                case "deposit" -> "Dépôt effectué avec succès.";
                case "withdraw" -> "Retrait effectué avec succès.";
                case "transfer" -> "Virement effectué avec succès.";
                default -> "Opération effectuée avec succès.";
            };

            request.getSession().setAttribute("success", successMessage);
            response.sendRedirect(request.getContextPath() + "/operations");
        } catch (RuntimeException exception) {
            request.setAttribute("error", exception.getMessage());
            request.setAttribute("accounts", accountDAO.findAll());
            request.getRequestDispatcher("/WEB-INF/views/operations/form.jsp")
                    .forward(request, response);
        }
    }

    private OperationType parseType(String value) {
        try {
            return value == null || value.isBlank()
                    ? null
                    : OperationType.valueOf(value);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    private LocalDateTime parseStartDate(String value) {
        try {
            return value == null || value.isBlank()
                    ? null
                    : LocalDate.parse(value).atStartOfDay();
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private LocalDateTime parseEndDate(String value) {
        try {
            return value == null || value.isBlank()
                    ? null
                    : LocalDate.parse(value).atTime(LocalTime.MAX);
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private BigDecimal parseAmount(String value) {
        try {
            return value == null || value.isBlank()
                    ? null
                    : new BigDecimal(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private int parsePage(String value) {
        try {
            return Math.max(Integer.parseInt(value), 0);
        } catch (Exception exception) {
            return 0;
        }
    }
}
