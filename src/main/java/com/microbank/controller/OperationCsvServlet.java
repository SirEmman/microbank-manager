package com.microbank.controller;

import com.microbank.dao.OperationDAO;
import com.microbank.model.Operation;
import com.microbank.model.OperationType;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@WebServlet("/operations/csv" )
public class OperationCsvServlet extends HttpServlet {

    private final OperationDAO operationDAO = new OperationDAO();
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            Long accountId = Long.parseLong(request.getParameter("accountId"));
            OperationType type = parseType(request.getParameter("type"));
            LocalDateTime from = parseStartDate(request.getParameter("from"));
            LocalDateTime to = parseEndDate(request.getParameter("to"));
            BigDecimal minAmount = parseAmount(request.getParameter("minAmount"));
            BigDecimal maxAmount = parseAmount(request.getParameter("maxAmount"));

            List<Operation> operations = operationDAO.findFiltered(
                    accountId, type, from, to, minAmount, maxAmount, 0, Integer.MAX_VALUE);

            response.setContentType("text/csv; charset=UTF-8");
            response.setHeader("Content-Disposition",
                    "attachment; filename=operations-compte-" + accountId + ".csv");

            PrintWriter writer = response.getWriter();
            writer.write("Date;Reference;Type;Montant;SoldeApres;Description\n");

            for (Operation operation : operations) {
                writer.printf("%s;%s;%s;%s;%s;%s%n",
                        csv(operation.getOperationDate().format(DATE_FORMAT)),
                        csv(operation.getReference()),
                        csv(operation.getType().name()),
                        csv(operation.getAmount().toString()),
                        csv(operation.getBalanceAfter().toString()),
                        csv(operation.getDescription()));
            }

            writer.flush();
        } catch (NumberFormatException exception) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant invalide.");
        }
    }

    private String csv(String value) {
        if (value == null) {
            return "";
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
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
}
