package com.yaminaaya.crowdfunding.servlet;

import java.io.IOException;
import java.sql.SQLException;

import com.yaminaaya.crowdfunding.dao.ProjectDao;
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

public class OwnerProjectDetailsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final UserProfileDao userProfileDao = new UserProfileDao();
    private final ProjectDao projectDao = new ProjectDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long userId = getAuthenticatedUserId(request);
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        UserProfileBean profile = requireOwnerProfile(userId, response);
        if (profile == null) {
            return;
        }

        Long projectId = parseProjectId(request.getParameter("id"));
        if (projectId == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Project id is required.");
            return;
        }

        try {
            boolean ownerOfProject = projectDao.isOwnerOfProject(projectId, userId);
            ProjectBean project = ownerOfProject
                    ? projectDao.findProjectByIdForOwner(projectId, userId)
                    : projectDao.findPublicProjectById(projectId);
            if (project == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Project not found.");
                return;
            }

            request.setAttribute("project", project);
            request.setAttribute("ownerOfProject", ownerOfProject);
            request.setAttribute("currencyOptions", CurrencyOptions.OPTIONS);
            request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
            request.getRequestDispatcher("/WEB-INF/views/project-details.jsp").forward(request, response);
        } catch (SQLException ex) {
            throw new ServletException("Unable to load project details", ex);
        }
    }

    private UserProfileBean requireOwnerProfile(Long userId, HttpServletResponse response) throws IOException, ServletException {
        try {
            UserProfileBean profile = userProfileDao.findById(userId);
            if (profile == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "User profile not found.");
                return null;
            }
            if (!"OWNER".equalsIgnoreCase(profile.getRole())) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Owner area is available only for owner accounts.");
                return null;
            }
            return profile;
        } catch (SQLException ex) {
            throw new ServletException("Unable to load owner profile", ex);
        }
    }

    private Long parseProjectId(String value) {
        if (InputValidator.isBlank(value)) {
            return null;
        }
        try {
            long parsed = Long.parseLong(value.trim());
            return parsed > 0 ? parsed : null;
        } catch (NumberFormatException ex) {
            return null;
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
}
