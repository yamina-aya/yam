package com.yaminaaya.crowdfunding.servlet;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.yaminaaya.crowdfunding.dao.AdminSponsorshipDao;
import com.yaminaaya.crowdfunding.dao.UserProfileDao;
import com.yaminaaya.crowdfunding.model.UserProfileBean;
import com.yaminaaya.crowdfunding.util.CurrencyOptions;
import com.yaminaaya.crowdfunding.util.CsrfTokenUtil;
import com.yaminaaya.crowdfunding.util.InputValidator;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class AdminSponsorshipsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final UserProfileDao userProfileDao = new UserProfileDao();
    private final AdminSponsorshipDao adminSponsorshipDao = new AdminSponsorshipDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long adminUserId = getAuthenticatedUserId(request);
        if (adminUserId == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        UserProfileBean adminProfile = requireAdminProfile(adminUserId, response);
        if (adminProfile == null) {
            return;
        }

        try {
            request.setAttribute("sponsorships", adminSponsorshipDao.findAll());
            request.setAttribute("currencyOptions", CurrencyOptions.OPTIONS);
            request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
            request.getRequestDispatcher("/WEB-INF/views/admin-sponsorships.jsp").forward(request, response);
        } catch (SQLException ex) {
            throw new ServletException("Unable to load sponsorships", ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long adminUserId = getAuthenticatedUserId(request);
        if (adminUserId == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        UserProfileBean adminProfile = requireAdminProfile(adminUserId, response);
        if (adminProfile == null) {
            return;
        }
        if (!CsrfTokenUtil.isValid(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token.");
            return;
        }
        request.setCharacterEncoding("UTF-8");
        String requestIdRaw = trim(request.getParameter("requestId"));
        List<String> errors = new ArrayList<>();
        Long requestId = null;

        if (InputValidator.isBlank(requestIdRaw)) {
            errors.add("Sponsorship request id is required.");
        } else {
            try {
                requestId = Long.parseLong(requestIdRaw);
                if (requestId <= 0) {
                    errors.add("Sponsorship request id is invalid.");
                }
            } catch (NumberFormatException ex) {
                errors.add("Sponsorship request id is invalid.");
            }
        }

        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            forwardWithData(request, response);
            return;
        }

        try {
            if (adminSponsorshipDao.findById(requestId) == null) {
                errors.add("Sponsorship request not found.");
                request.setAttribute("errors", errors);
                forwardWithData(request, response);
                return;
            }
            if (!adminSponsorshipDao.cancelByAdmin(requestId)) {
                errors.add("Sponsorship is already cancelled or cannot be cancelled.");
                request.setAttribute("errors", errors);
                forwardWithData(request, response);
                return;
            }
            response.sendRedirect(request.getContextPath() + "/admin/sponsorships?success="
                    + URLEncoder.encode("Sponsorship cancelled successfully.", StandardCharsets.UTF_8));
        } catch (SQLException ex) {
            throw new ServletException("Unable to cancel sponsorship", ex);
        }
    }

    private void forwardWithData(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("sponsorships", adminSponsorshipDao.findAll());
        } catch (SQLException ex) {
            throw new ServletException("Unable to load sponsorships", ex);
        }
        request.setAttribute("currencyOptions", CurrencyOptions.OPTIONS);
        request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
        request.getRequestDispatcher("/WEB-INF/views/admin-sponsorships.jsp").forward(request, response);
    }

    private UserProfileBean requireAdminProfile(Long userId, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            UserProfileBean profile = userProfileDao.findById(userId);
            if (profile == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "User profile not found.");
                return null;
            }
            if (!"ADMIN".equalsIgnoreCase(profile.getRole())) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Admin access required.");
                return null;
            }
            return profile;
        } catch (SQLException ex) {
            throw new ServletException("Unable to load user profile", ex);
        }
    }

    private Long getAuthenticatedUserId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object rawUserId = session.getAttribute("userId");
        if (rawUserId instanceof Long) {
            return (Long) rawUserId;
        }
        if (rawUserId instanceof Integer) {
            return ((Integer) rawUserId).longValue();
        }
        if (rawUserId instanceof String) {
            try {
                return Long.parseLong((String) rawUserId);
            } catch (NumberFormatException ex) {
                return null;
            }
        }
        return null;
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
