package com.microbank.controller;

import com.microbank.dao.ClientDAO;
import com.microbank.model.Client;
import com.microbank.dao.AccountDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/clients/*" )
public class ClientServlet extends HttpServlet {

    private static final int PAGE_SIZE = 5;
    private final ClientDAO clientDAO = new ClientDAO();
    private final AccountDAO accountDAO = new AccountDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getPathInfo();

        if ("/new".equals(path)) {
            request.getRequestDispatcher("/WEB-INF/views/clients/form.jsp")
                    .forward(request, response);
            return;
        }

        if ("/edit".equals(path)) {
            Long id = Long.parseLong(request.getParameter("id"));
            Client client = clientDAO.findById(id);
            request.setAttribute("client", client);
            request.getRequestDispatcher("/WEB-INF/views/clients/edit.jsp")
                    .forward(request, response);
            return;
        }

        if ("/delete".equals(path)) {
            deleteClient(request, response);
            return;
        }

        showList(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String path = request.getPathInfo();

        try {
            if ("/update".equals(path)) {
                updateClient(request, response);
            } else {
                createClient(request, response);
            }
        } catch (RuntimeException exception) {
            request.setAttribute("error", "Veuillez vérifier les informations saisies.");
            request.getRequestDispatcher("/WEB-INF/views/clients/form.jsp")
                    .forward(request, response);
        }
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String search = request.getParameter("search");
        int page = parsePage(request.getParameter("page"));
        int size = parseSize(request.getParameter("size"));
        long totalClients = clientDAO.count(search);
        int totalPages = (int) Math.ceil((double) totalClients / size);

        if (totalPages > 0 && page >= totalPages) {
            page = totalPages - 1;
        }

        List<Client> clients = clientDAO.findPage(search, page, size);
        
        request.setAttribute("clients", clients);
        request.setAttribute("search", search == null ? "" : search);
        request.setAttribute("currentPage", page);
        request.setAttribute("pageSize", size);
        request.setAttribute("totalPages", totalPages);

        Object success = request.getSession().getAttribute("success");
        if (success != null) {
            request.setAttribute("success", success);
            request.getSession().removeAttribute("success");
        }

        Object error = request.getSession().getAttribute("error");
        if (error != null) {
            request.setAttribute("error", error);
            request.getSession().removeAttribute("error");
        }

        request.getRequestDispatcher("/WEB-INF/views/clients/list.jsp")
                .forward(request, response);
    }

    private void createClient(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Client client = Client.builder()
                .firstName(required(request, "firstName"))
                .lastName(required(request, "lastName"))
                .birthDate(LocalDate.parse(required(request, "birthDate")))
                .phone(required(request, "phone"))
                .email(request.getParameter("email"))
                .address(request.getParameter("address"))
                .identityNumber(required(request, "identityNumber"))
                .build();

        clientDAO.save(client);
        request.getSession().setAttribute("success", "Client ajouté avec succès.");
        response.sendRedirect(request.getContextPath() + "/clients");
    }

    private void updateClient(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Long id = Long.parseLong(required(request, "id"));
        Client client = clientDAO.findById(id);

        if (client == null) {
            throw new IllegalArgumentException("Client introuvable.");
        }

        client.setFirstName(required(request, "firstName"));
        client.setLastName(required(request, "lastName"));
        client.setBirthDate(LocalDate.parse(required(request, "birthDate")));
        client.setPhone(required(request, "phone"));
        client.setEmail(request.getParameter("email"));
        client.setAddress(request.getParameter("address"));
        client.setIdentityNumber(required(request, "identityNumber"));

        clientDAO.update(client);
        request.getSession().setAttribute("success", "Client modifié avec succès.");
        response.sendRedirect(request.getContextPath() + "/clients");
    }

    private String required(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Champ obligatoire : " + name);
        }
        return value.trim();
    }

    private int parsePage(String value) {
        try {
            return Math.max(Integer.parseInt(value), 0);
        } catch (Exception exception) {
            return 0;
        }
    }

    private int parseSize(String value) {
        try {
            int size = Integer.parseInt(value);
            return size == 10 || size == 20 || size == 50 ? size : PAGE_SIZE;
        } catch (Exception exception) {
            return PAGE_SIZE;
        }
    }

    private void deleteClient(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Long id = Long.parseLong(required(request, "id"));
        long accountCount = accountDAO.countByClientId(id);

        if (accountCount > 0) {
            request.getSession().setAttribute(
                    "error",
                    "Impossible de supprimer ce client : il possède encore un ou plusieurs comptes.");
            response.sendRedirect(request.getContextPath() + "/clients");
            return;
        }

        clientDAO.delete(id);
        request.getSession().setAttribute("success", "Client supprimé avec succès.");
        response.sendRedirect(request.getContextPath() + "/clients");
    }
}
