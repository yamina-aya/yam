package com.yaminaaya.crowdfunding.servlet;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;

import com.yaminaaya.crowdfunding.dao.ProjectDao;
import com.yaminaaya.crowdfunding.dao.UserProfileDao;
import com.yaminaaya.crowdfunding.model.ProjectBean;
import com.yaminaaya.crowdfunding.model.UserProfileBean;
import com.yaminaaya.crowdfunding.util.CurrencyOptions;
import com.yaminaaya.crowdfunding.util.CsrfTokenUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class MyProjectsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final List<String> STATE_OPTIONS = List.of("ALL", "DRAFT", "ACTIVE", "CLOSED", "ARCHIVED");
    private static final Set<String> STATE_OPTIONS_SET = Set.copyOf(STATE_OPTIONS);
    private static final String DELETE_ACTION = "DELETE";

    private final ProjectDao projectDao = new ProjectDao();
    private final UserProfileDao userProfileDao = new UserProfileDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long userId = getAuthenticatedUserId(request);
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            UserProfileBean profile = userProfileDao.findById(userId);
            if (profile == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "User profile not found.");
                return;
            }
            String name = trim(request.getParameter("name"));
            String type = trim(request.getParameter("type"));
            String state = trim(request.getParameter("state"));
            String normalizedState = normalizeState(state);
            if (normalizedState == null && state != null && !state.isBlank()) {
                request.setAttribute("errors", List.of("Filter state is invalid."));
            }
            if ("ALL".equals(normalizedState)) {
                normalizedState = null;
            }
            List<ProjectBean> projects = projectDao.findProjectsByOwnerId(userId,
                    new ProjectDao.MyProjectFilter(name, type, normalizedState));
            request.setAttribute("projects", projects);
            request.setAttribute("ownerUsername", profile.getUsername());
            request.setAttribute("name", name);
            request.setAttribute("type", type);
            request.setAttribute("state", normalizedState == null ? "ALL" : normalizedState);
            request.setAttribute("stateOptions", STATE_OPTIONS);
            request.setAttribute("currencyOptions", CurrencyOptions.OPTIONS);
            request.setAttribute("filterExpanded", !isBlank(name) || !isBlank(type) || normalizedState != null);
            request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
            request.getRequestDispatcher("/WEB-INF/views/my-projects.jsp").forward(request, response);
        } catch (SQLException ex) {
            throw new ServletException("Unable to load your projects", ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long userId = getAuthenticatedUserId(request);
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        if (!CsrfTokenUtil.isValid(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token.");
            return;
        }

        request.setCharacterEncoding("UTF-8");
        String action = trim(request.getParameter("action"));
        if (!DELETE_ACTION.equals(action)) {
            redirectWithMessage(response, request, "error", "Action is invalid.");
            return;
        }

        Long projectId = parseProjectId(request.getParameter("projectId"));
        if (projectId == null) {
            redirectWithMessage(response, request, "error", "Project ID is invalid.");
            return;
        }

        try {
            if (!projectDao.deleteProjectByOwner(projectId, userId)) {
                redirectWithMessage(response, request, "error", "Project not found or cannot be deleted.");
                return;
            }
            redirectWithMessage(response, request, "success", "Project deleted successfully.");
        } catch (SQLException ex) {
            throw new ServletException("Unable to delete project", ex);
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

    private String normalizeState(String state) {
        if (isBlank(state)) {
            return "ALL";
        }
        String normalized = state.trim().toUpperCase();
        return STATE_OPTIONS_SET.contains(normalized) ? normalized : null;
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private Long parseProjectId(String rawProjectId) {
        if (isBlank(rawProjectId)) {
            return null;
        }
        try {
            long parsed = Long.parseLong(rawProjectId.trim());
            return parsed > 0 ? parsed : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private void redirectWithMessage(HttpServletResponse response, HttpServletRequest request,
                                     String key, String message) throws IOException {
        response.sendRedirect(request.getContextPath() + "/project/mine?" + key + "="
                + URLEncoder.encode(message, StandardCharsets.UTF_8));
    }
}
