package com.microbank.controller;

import com.microbank.dao.AccountDAO;
import com.microbank.model.Account;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/accounts/details" )
public class AccountDetailsServlet extends HttpServlet {

    private final AccountDAO accountDAO = new AccountDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            Long id = Long.parseLong(request.getParameter("id"));
            Account account = accountDAO.findDetailsById(id);

            if (account == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Compte introuvable.");
                return;
            }

            request.setAttribute("account", account);
            request.getRequestDispatcher("/WEB-INF/views/accounts/details.jsp")
                    .forward(request, response);
        } catch (NumberFormatException exception) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant invalide.");
        }
    }
}
