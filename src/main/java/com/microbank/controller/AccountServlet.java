package com.microbank.controller;

import com.microbank.dao.AccountDAO;
import com.microbank.dao.ClientDAO;
import com.microbank.model.Account;
import com.microbank.model.AccountType;
import com.microbank.model.Client;
import com.microbank.model.User;
import com.microbank.service.OperationService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@WebServlet("/accounts/*" )
public class AccountServlet extends HttpServlet {

    private final AccountDAO accountDAO = new AccountDAO();
    private final ClientDAO clientDAO = new ClientDAO();
    private final OperationService operationService = new OperationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getPathInfo();

        if ("/new".equals(path)) {
            List<Client> clients = clientDAO.findPage("", 0, 1000);
            request.setAttribute("clients", clients);
            request.getRequestDispatcher("/WEB-INF/views/accounts/form.jsp")
                    .forward(request, response);
            return;
        }

        request.setAttribute("accounts", accountDAO.findAll());
        request.getRequestDispatcher("/WEB-INF/views/accounts/list.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        try {
            Long clientId = Long.parseLong(request.getParameter("clientId"));
            AccountType type = AccountType.valueOf(request.getParameter("type"));
            BigDecimal initialDeposit = new BigDecimal(request.getParameter("initialDeposit"));
            Client client = clientDAO.findById(clientId);

            if (client == null || initialDeposit.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Données invalides.");
            }

            Account account = Account.builder()
                    .accountNumber(generateAccountNumber())
                    .type(type)
                    .balance(BigDecimal.ZERO)
                    .client(client)
                    .build();

            accountDAO.save(account);

            if (initialDeposit.compareTo(BigDecimal.ZERO) > 0) {
                User currentUser = (User) request.getSession()
                        .getAttribute("currentUser");
                operationService.deposit(
                        account.getId(), initialDeposit,
                        "Dépôt initial", currentUser.getId());
            }

            response.sendRedirect(request.getContextPath() + "/accounts");
        } catch (RuntimeException exception) {
            request.setAttribute("error", "Impossible de créer le compte. Vérifiez les données saisies.");
            request.setAttribute("clients", clientDAO.findPage("", 0, 1000));
            request.getRequestDispatcher("/WEB-INF/views/accounts/form.jsp")
                    .forward(request, response);
        }
    }

    private String generateAccountNumber() {
        return "AC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
