package com.yaminaaya.crowdfunding.servlet;

import java.io.IOException;
import java.sql.SQLException;

import com.yaminaaya.crowdfunding.dao.AdminProjectDao;
import com.yaminaaya.crowdfunding.dao.UserProfileDao;
import com.yaminaaya.crowdfunding.model.ProjectBean;
import com.yaminaaya.crowdfunding.model.UserProfileBean;
import com.yaminaaya.crowdfunding.util.CurrencyOptions;
import com.yaminaaya.crowdfunding.util.CsrfTokenUtil;
import com.yaminaaya.crowdfunding.util.InputValidator;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class AdminProjectsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final UserProfileDao userProfileDao = new UserProfileDao();
    private final AdminProjectDao adminProjectDao = new AdminProjectDao();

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

        String projectIdRaw = trim(request.getParameter("projectId"));
        try {
            if (!InputValidator.isBlank(projectIdRaw)) {
                long projectId = Long.parseLong(projectIdRaw);
                if (projectId <= 0) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Project id is invalid.");
                    return;
                }
                ProjectBean project = adminProjectDao.findById(projectId);
                if (project == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Project not found.");
                    return;
                }
                request.setAttribute("project", project);
                request.setAttribute("currencyOptions", CurrencyOptions.OPTIONS);
                request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
                request.getRequestDispatcher("/WEB-INF/views/admin-project-detail.jsp").forward(request, response);
                return;
            }

            request.setAttribute("projects", adminProjectDao.findAllProjects());
            request.setAttribute("currencyOptions", CurrencyOptions.OPTIONS);
            request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
            request.getRequestDispatcher("/WEB-INF/views/admin-projects.jsp").forward(request, response);
        } catch (NumberFormatException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Project id is invalid.");
        } catch (SQLException ex) {
            throw new ServletException("Unable to load admin projects area", ex);
        }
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
