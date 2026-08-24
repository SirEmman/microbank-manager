package com.microbank.controller;

import com.microbank.dao.UserDAO;
import com.microbank.model.Role;
import com.microbank.model.UserStatus;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/users" )
public class UserServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAdmin(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès réservé aux administrateurs.");
            return;
        }

        request.setAttribute("users", userDAO.findAll());
        request.getRequestDispatcher("/WEB-INF/views/users/list.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        if (!isAdmin(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès réservé aux administrateurs.");
            return;
        }

        try {
            Long id = Long.parseLong(request.getParameter("id"));
            UserStatus status = UserStatus.valueOf(request.getParameter("status"));
            userDAO.updateStatus(id, status);
            request.getSession().setAttribute("success", "Statut de l'utilisateur modifié.");
            response.sendRedirect(request.getContextPath() + "/users");
        } catch (RuntimeException exception) {
            request.getSession().setAttribute("error", "Impossible de modifier le statut.");
            response.sendRedirect(request.getContextPath() + "/users");
        }
    }

    private boolean isAdmin(HttpServletRequest request) {
        Object currentUser = request.getSession(false) == null
                ? null
                : request.getSession(false).getAttribute("currentUser");

        return currentUser instanceof com.microbank.model.User user
                && user.getRole() == Role.ADMIN;
    }
}
