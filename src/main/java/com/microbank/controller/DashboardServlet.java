package com.microbank.controller;

import com.microbank.dao.DashboardDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/dashboard" )
public class DashboardServlet extends HttpServlet {

    private final DashboardDAO dashboardDAO = new DashboardDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("clientCount", dashboardDAO.countClients());
        request.setAttribute("accountCount", dashboardDAO.countAccounts());
        request.setAttribute("operationCount", dashboardDAO.countOperations());
        request.setAttribute("totalBalance", dashboardDAO.totalBalance());

        request.getRequestDispatcher("/WEB-INF/views/dashboard/index.jsp")
                .forward(request, response);
    }
}
