package com.microbank.controller;

import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.microbank.dao.AccountDAO;
import com.microbank.model.Account;
import com.microbank.model.Operation;
import com.microbank.model.OperationType;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

@WebServlet("/operations/pdf" )
public class StatementPdfServlet extends HttpServlet {

    private final AccountDAO accountDAO = new AccountDAO();
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            Long accountId = Long.parseLong(request.getParameter("accountId"));
            Account account = accountDAO.findDetailsById(accountId);

            if (account == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Compte introuvable.");
                return;
            }

            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition",
                    "attachment; filename=releve-" + account.getAccountNumber() + ".pdf");

            Document document = new Document();
            PdfWriter.getInstance(document, response.getOutputStream());
            document.open();

            document.add(new Paragraph("MICROBANK"));
            document.add(new Paragraph("RELEVÉ DE COMPTE"));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Client : "
                    + account.getClient().getFirstName() + " "
                    + account.getClient().getLastName()));
            document.add(new Paragraph("Compte : " + account.getAccountNumber()));
            document.add(new Paragraph("Type : " + account.getType()));
            document.add(new Paragraph("Solde final : " + account.getBalance() + " FCFA"));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.addCell(new Phrase("Date"));
            table.addCell(new Phrase("Référence"));
            table.addCell(new Phrase("Type"));
            table.addCell(new Phrase("Montant"));
            table.addCell(new Phrase("Solde après"));

            BigDecimal totalDeposits = BigDecimal.ZERO;
            BigDecimal totalWithdrawals = BigDecimal.ZERO;

            for (Operation operation : account.getOperations()) {
                table.addCell(operation.getOperationDate().format(DATE_FORMAT));
                table.addCell(operation.getReference());
                table.addCell(operation.getType().name());
                table.addCell(operation.getAmount() + " FCFA");
                table.addCell(operation.getBalanceAfter() + " FCFA");

                if (operation.getType() == OperationType.DEPOT
                        || operation.getType() == OperationType.VIREMENT_ENTRANT) {
                    totalDeposits = totalDeposits.add(operation.getAmount());
                } else {
                    totalWithdrawals = totalWithdrawals.add(operation.getAmount());
                }
            }

            document.add(table);
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Total des dépôts : " + totalDeposits + " FCFA"));
            document.add(new Paragraph("Total des retraits : " + totalWithdrawals + " FCFA"));
            document.close();
        } catch (NumberFormatException exception) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant invalide.");
        }
    }
}
