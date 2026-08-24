package com.microbank.controller;

import com.microbank.dao.UserDAO;
import com.microbank.model.User;
import com.microbank.model.UserStatus;
import com.microbank.util.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/login" )
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String login = request.getParameter("login");
        String password = request.getParameter("password");

        if (login == null || login.isBlank() || password == null || password.isBlank()) {
            request.setAttribute("error", "Le login et le mot de passe sont obligatoires.");
            doGet(request, response);
            return;
        }

        User user = userDAO.findByLogin(login.trim());

        if (user == null
                || user.getStatus() != UserStatus.ACTIVE
                || !PasswordUtil.matches(password, user.getPassword())) {
            request.setAttribute("error", "Login ou mot de passe incorrect.");
            doGet(request, response);
            return;
        }

        HttpSession session = request.getSession();
        session.setAttribute("currentUser", user);

        response.sendRedirect(request.getContextPath() + "/dashboard");
    }
}
