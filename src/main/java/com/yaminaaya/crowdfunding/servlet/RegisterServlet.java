package com.yaminaaya.crowdfunding.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.yaminaaya.crowdfunding.dao.AuthDao;
import com.yaminaaya.crowdfunding.util.CsrfTokenUtil;
import com.yaminaaya.crowdfunding.util.InputValidator;
import com.yaminaaya.crowdfunding.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class RegisterServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
        request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!CsrfTokenUtil.isValid(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token.");
            return;
        }

        request.setCharacterEncoding("UTF-8");
        String fullName = trim(request.getParameter("fullName"));
        String firstName = extractFirstName(fullName);
        String lastName = extractLastName(fullName);
        String username = trim(request.getParameter("username"));
        String email = trim(request.getParameter("email"));
        String role = trim(request.getParameter("role"));
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        List<String> errors = validate(fullName, firstName, lastName, username, email, role, password, confirmPassword);

        try {
            AuthDao authDao = new AuthDao();
            if (errors.isEmpty() && authDao.usernameExists(username)) {
                errors.add("Username is already taken.");
            }
            if (errors.isEmpty() && authDao.emailExists(email)) {
                errors.add("Email is already in use.");
            }
            if (!errors.isEmpty()) {
                request.setAttribute("errors", errors);
                request.setAttribute("fullName", fullName);
                request.setAttribute("username", username);
                request.setAttribute("email", email);
                request.setAttribute("role", role);
                request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
                request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
                return;
            }

            authDao.createUser(firstName, lastName, username, email, role, PasswordUtil.hashPassword(password));
            response.sendRedirect(request.getContextPath() + "/login?registered=1");
        } catch (SQLException ex) {
            throw new ServletException("Unable to register", ex);
        }
    }

    private List<String> validate(String fullName, String firstName, String lastName, String username, String email, String role,
                                  String password, String confirmPassword) {
        List<String> errors = new ArrayList<>();
        if (InputValidator.isBlank(fullName) || fullName.length() > 161) {
            errors.add("Full name is required and must be 161 characters or less.");
        }
        if (!InputValidator.isValidName(firstName)) {
            errors.add("Full name must include a valid first name (max 80 characters).");
        }
        if (!InputValidator.isValidName(lastName)) {
            errors.add("Full name must include a valid last name (max 80 characters).");
        }
        if (!InputValidator.isValidUsername(username)) {
            errors.add("Username is required and must be between 3 and 50 characters.");
        }
        if (!InputValidator.isValidEmail(email)) {
            errors.add("A valid email is required.");
        }
        if (!InputValidator.isValidRegistrationRole(role)) {
            errors.add("Role must be Project owner or Sponsor.");
        }
        if (!InputValidator.isStrongPassword(password)) {
            errors.add("Password must be at least 10 characters and contain upper, lower, digit and symbol.");
        }
        if (confirmPassword == null || !confirmPassword.equals(password)) {
            errors.add("Password confirmation does not match.");
        }
        return errors;
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private String extractFirstName(String fullName) {
        if (InputValidator.isBlank(fullName)) {
            return null;
        }
        String[] parts = fullName.trim().split("\\s+");
        return parts[0];
    }

    private String extractLastName(String fullName) {
        if (InputValidator.isBlank(fullName)) {
            return null;
        }
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length < 2) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 1; i < parts.length; i++) {
            if (builder.length() > 0) {
                builder.append(' ');
            }
            builder.append(parts[i]);
        }
        return builder.toString();
    }
}
