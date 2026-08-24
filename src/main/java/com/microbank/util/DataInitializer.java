package com.microbank.util;

import com.microbank.dao.UserDAO;
import com.microbank.model.Role;
import com.microbank.model.User;
import com.microbank.model.UserStatus;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class DataInitializer implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        UserDAO userDAO = new UserDAO();
        User existingUser = userDAO.findByLogin("admin");

        if (existingUser == null) {
            User admin = User.builder()
                    .firstName("Administrateur")
                    .lastName("MicroBank")
                    .login("admin")
                    .password(PasswordUtil.hash("admin123"))
                    .role(Role.ADMIN)
                    .status(UserStatus.ACTIVE)
                    .build();

            userDAO.save(admin);
            System.out.println("Utilisateur de test créé : admin / admin123");
        }
    }
}
