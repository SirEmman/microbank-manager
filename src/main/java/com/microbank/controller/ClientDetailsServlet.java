package com.microbank.controller;

import com.microbank.dao.ClientDAO;
import com.microbank.model.Client;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/clients/details" )
public class ClientDetailsServlet extends HttpServlet {

    private final ClientDAO clientDAO = new ClientDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            Long id = Long.parseLong(request.getParameter("id"));
            Client client = clientDAO.findDetailsById(id);

            if (client == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Client introuvable.");
                return;
            }

            request.setAttribute("client", client);
            request.getRequestDispatcher("/WEB-INF/views/clients/details.jsp")
                    .forward(request, response);
        } catch (NumberFormatException exception) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant invalide.");
        }
    }
}
