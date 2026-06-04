package com.yaminaaya.crowdfunding.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.yaminaaya.crowdfunding.dao.AdminUserDao;
import com.yaminaaya.crowdfunding.dao.UserProfileDao;
import com.yaminaaya.crowdfunding.model.UserProfileBean;
import com.yaminaaya.crowdfunding.util.CsrfTokenUtil;
import com.yaminaaya.crowdfunding.util.InputValidator;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class AdminUsersServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Set<String> ALLOWED_ACTIONS = Set.of("BLOCK", "UNBLOCK", "DELETE");
    private static final Set<String> BLOCKABLE_STATUSES = Set.of("ACTIVE", "FLAGGED");

    private final UserProfileDao userProfileDao = new UserProfileDao();
    private final AdminUserDao adminUserDao = new AdminUserDao();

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
            request.setAttribute("users", adminUserDao.findAllUsers());
        } catch (SQLException ex) {
            throw new ServletException("Unable to load users", ex);
        }
        request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
        request.getRequestDispatcher("/WEB-INF/views/admin-users.jsp").forward(request, response);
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
        String action = trim(request.getParameter("action"));
        String targetUserIdRaw = trim(request.getParameter("targetUserId"));
        List<String> errors = new ArrayList<>();

        if (InputValidator.isBlank(action) || !ALLOWED_ACTIONS.contains(action)) {
            errors.add("Action is invalid.");
        }

        Long targetUserId = null;
        if (InputValidator.isBlank(targetUserIdRaw)) {
            errors.add("Target user is required.");
        } else {
            try {
                targetUserId = Long.parseLong(targetUserIdRaw);
                if (targetUserId <= 0) {
                    errors.add("Target user is invalid.");
                }
            } catch (NumberFormatException ex) {
                errors.add("Target user is invalid.");
            }
        }

        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            forwardWithUsers(request, response);
            return;
        }

        try {
            UserProfileBean target = adminUserDao.findById(targetUserId);
            if (target == null) {
                errors.add("Target user was not found.");
                request.setAttribute("errors", errors);
                forwardWithUsers(request, response);
                return;
            }
            if (Long.valueOf(target.getId()).equals(adminUserId)) {
                errors.add("You cannot perform this action on your own account.");
                request.setAttribute("errors", errors);
                forwardWithUsers(request, response);
                return;
            }
            if ("ADMIN".equalsIgnoreCase(target.getRole())) {
                errors.add("Admin accounts cannot be modified here.");
                request.setAttribute("errors", errors);
                forwardWithUsers(request, response);
                return;
            }

            String success;
            if ("BLOCK".equals(action)) {
                if (!BLOCKABLE_STATUSES.contains(target.getStatus())) {
                    errors.add("Only active or flagged users can be blocked.");
                    request.setAttribute("errors", errors);
                    forwardWithUsers(request, response);
                    return;
                }
                if (!adminUserDao.setStatus(targetUserId, "BLOCKED")) {
                    errors.add("Unable to block this user.");
                    request.setAttribute("errors", errors);
                    forwardWithUsers(request, response);
                    return;
                }
                success = "User blocked successfully.";
            } else if ("UNBLOCK".equals(action)) {
                if (!"BLOCKED".equalsIgnoreCase(target.getStatus())) {
                    errors.add("Only blocked users can be unblocked.");
                    request.setAttribute("errors", errors);
                    forwardWithUsers(request, response);
                    return;
                }
                if (!adminUserDao.setStatus(targetUserId, "ACTIVE")) {
                    errors.add("Unable to unblock this user.");
                    request.setAttribute("errors", errors);
                    forwardWithUsers(request, response);
                    return;
                }
                success = "User unblocked successfully.";
            } else {
                if (adminUserDao.hasOwnedProjects(targetUserId)) {
                    errors.add("Cannot delete a user who owns at least one project.");
                    request.setAttribute("errors", errors);
                    forwardWithUsers(request, response);
                    return;
                }
                if (!adminUserDao.deleteUser(targetUserId)) {
                    errors.add("Unable to delete this user.");
                    request.setAttribute("errors", errors);
                    forwardWithUsers(request, response);
                    return;
                }
                success = "User deleted successfully.";
            }

            response.sendRedirect(request.getContextPath() + "/admin/users?success="
                    + java.net.URLEncoder.encode(success, java.nio.charset.StandardCharsets.UTF_8));
        } catch (SQLException ex) {
            throw new ServletException("Unable to process user action", ex);
        }
    }

    private void forwardWithUsers(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("users", adminUserDao.findAllUsers());
        } catch (SQLException ex) {
            throw new ServletException("Unable to load users", ex);
        }
        request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
        request.getRequestDispatcher("/WEB-INF/views/admin-users.jsp").forward(request, response);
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
