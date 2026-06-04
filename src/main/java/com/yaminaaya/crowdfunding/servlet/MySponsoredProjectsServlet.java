package com.yaminaaya.crowdfunding.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;

import com.yaminaaya.crowdfunding.dao.SponsorshipRequestDao;
import com.yaminaaya.crowdfunding.dao.UserProfileDao;
import com.yaminaaya.crowdfunding.model.SponsorshipRequestBean;
import com.yaminaaya.crowdfunding.model.UserProfileBean;
import com.yaminaaya.crowdfunding.util.CurrencyOptions;
import com.yaminaaya.crowdfunding.util.CsrfTokenUtil;
import com.yaminaaya.crowdfunding.util.InputValidator;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class MySponsoredProjectsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private static final List<String> STATE_OPTIONS = List.of("ALL", "REQUESTED", "CONFIRMED", "DECLINED", "CANCELLED", "IN_PROGRESS", "FINISHED");
    private static final Set<String> STATE_OPTIONS_SET = Set.copyOf(STATE_OPTIONS);
    private static final Set<String> ACTION_OPTIONS = Set.of("CONFIRMED", "DECLINED");

    private final UserProfileDao userProfileDao = new UserProfileDao();
    private final SponsorshipRequestDao sponsorshipRequestDao = new SponsorshipRequestDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long userId = getAuthenticatedUserId(request);
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        UserProfileBean profile;
        try {
            profile = userProfileDao.findById(userId);
        } catch (SQLException ex) {
            throw new ServletException("Unable to load sponsor profile", ex);
        }
        if (profile == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "User profile not found.");
            return;
        }
        if (!"SPONSOR".equalsIgnoreCase(profile.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Sponsor area is available only for sponsor accounts.");
            return;
        }

        String state = trim(request.getParameter("state"));
        String normalizedState = normalizeState(state);
        if (!InputValidator.isBlank(state) && normalizedState == null) {
            request.setAttribute("errors", List.of("Filter state is invalid."));
        }
        if (normalizedState == null) {
            normalizedState = "ALL";
        }

        try {
            List<SponsorshipRequestBean> items = sponsorshipRequestDao.findBySponsor(userId, "ALL".equals(normalizedState) ? null : normalizedState);
            request.setAttribute("sponsoredProjects", items);
        } catch (SQLException ex) {
            throw new ServletException("Unable to load sponsored projects", ex);
        }

        request.setAttribute("state", normalizedState);
        request.setAttribute("stateOptions", STATE_OPTIONS);
        request.setAttribute("currencyOptions", CurrencyOptions.OPTIONS);
        request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
        request.getRequestDispatcher("/WEB-INF/views/my-sponsored-projects.jsp").forward(request, response);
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

        try {
            UserProfileBean profile = userProfileDao.findById(userId);
            if (profile == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "User profile not found.");
                return;
            }
            if (!"SPONSOR".equalsIgnoreCase(profile.getRole())) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Sponsor area is available only for sponsor accounts.");
                return;
            }
        } catch (SQLException ex) {
            throw new ServletException("Unable to load sponsor profile", ex);
        }

        Long requestId = parsePositiveLong(request.getParameter("requestId"));
        String action = normalizeAction(trim(request.getParameter("action")));
        if (requestId == null || action == null) {
            response.sendRedirect(request.getContextPath() + "/sponsor/mine?updated=0");
            return;
        }

        try {
            boolean updated = sponsorshipRequestDao.updateInviteStatusBySponsor(requestId, userId, action);
            response.sendRedirect(request.getContextPath() + "/sponsor/mine?updated=" + (updated ? "1" : "0"));
        } catch (SQLException ex) {
            throw new ServletException("Unable to update invite status", ex);
        }
    }

    private String normalizeState(String state) {
        if (InputValidator.isBlank(state)) {
            return null;
        }
        String normalized = state.trim().toUpperCase();
        if ("CANCELED".equals(normalized)) {
            normalized = "CANCELLED";
        }
        return STATE_OPTIONS_SET.contains(normalized) ? normalized : null;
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

    private String normalizeAction(String action) {
        if (InputValidator.isBlank(action)) {
            return null;
        }
        String normalized = action.toUpperCase();
        return ACTION_OPTIONS.contains(normalized) ? normalized : null;
    }

    private Long parsePositiveLong(String value) {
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

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
