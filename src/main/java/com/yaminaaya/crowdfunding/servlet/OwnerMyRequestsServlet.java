package com.yaminaaya.crowdfunding.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;

import com.yaminaaya.crowdfunding.dao.ProjectDao;
import com.yaminaaya.crowdfunding.dao.SponsorshipRequestDao;
import com.yaminaaya.crowdfunding.dao.UserProfileDao;
import com.yaminaaya.crowdfunding.model.ProjectBean;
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

public class OwnerMyRequestsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private static final List<String> STATE_OPTIONS = List.of("ALL", "REQUESTED", "CONFIRMED", "DECLINED", "CANCELLED");
    private static final Set<String> STATE_OPTIONS_SET = Set.copyOf(STATE_OPTIONS);
    private static final Set<String> ACTION_OPTIONS = Set.of("CONFIRMED", "DECLINED");
    private static final String INVITE_FORM_TYPE = "invite";
    private static final int MAX_SPONSOR_RESULTS = 50;

    private final UserProfileDao userProfileDao = new UserProfileDao();
    private final SponsorshipRequestDao sponsorshipRequestDao = new SponsorshipRequestDao();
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

        String state = trim(request.getParameter("state"));
        String normalizedState = normalizeState(state);
        if (!InputValidator.isBlank(state) && normalizedState == null) {
            request.setAttribute("errors", List.of("Filter state is invalid."));
        }
        if (normalizedState == null) {
            normalizedState = "ALL";
        }
        String sponsorQuery = trim(request.getParameter("sponsorQuery"));

        try {
            List<SponsorshipRequestBean> items =
                    sponsorshipRequestDao.findByOwner(userId, "ALL".equals(normalizedState) ? null : normalizedState);
            request.setAttribute("ownerRequests", items);
            request.setAttribute("inviteProjects", findInviteProjects(userId));
            request.setAttribute("sponsors", userProfileDao.findSponsors(sponsorQuery, MAX_SPONSOR_RESULTS));
        } catch (SQLException ex) {
            throw new ServletException("Unable to load owner requests", ex);
        }

        request.setAttribute("state", normalizedState);
        request.setAttribute("stateOptions", STATE_OPTIONS);
        request.setAttribute("sponsorQuery", sponsorQuery);
        request.setAttribute("currencyOptions", CurrencyOptions.OPTIONS);
        request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
        request.getRequestDispatcher("/WEB-INF/views/owner-my-requests.jsp").forward(request, response);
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

        UserProfileBean profile = requireOwnerProfile(userId, response);
        if (profile == null) {
            return;
        }

        String formType = trim(request.getParameter("formType"));
        if (INVITE_FORM_TYPE.equals(formType)) {
            handleInvitePost(request, response, userId);
            return;
        }

        String action = trim(request.getParameter("action"));
        String normalizedAction = normalizeAction(action);
        Long requestId = parsePositiveLong(request.getParameter("requestId"));
        if (normalizedAction == null || requestId == null) {
            response.sendRedirect(request.getContextPath() + "/owner/requests?updated=0");
            return;
        }

        try {
            boolean updated = sponsorshipRequestDao.updateRequestStatusByOwner(requestId, userId, normalizedAction);
            response.sendRedirect(request.getContextPath() + "/owner/requests?updated=" + (updated ? "1" : "0"));
        } catch (SQLException ex) {
            throw new ServletException("Unable to update request status", ex);
        }
    }

    private void handleInvitePost(HttpServletRequest request, HttpServletResponse response, long ownerUserId)
            throws IOException, ServletException {
        Long sponsorUserId = parsePositiveLong(request.getParameter("sponsorUserId"));
        Long projectId = parsePositiveLong(request.getParameter("projectId"));
        String message = trim(request.getParameter("inviteMessage"));

        if (sponsorUserId == null || projectId == null) {
            response.sendRedirect(request.getContextPath() + "/owner/requests?inviteSent=0");
            return;
        }
        if (!InputValidator.isBlank(message) && message.length() > 5000) {
            response.sendRedirect(request.getContextPath() + "/owner/requests?inviteSent=0");
            return;
        }

        try {
            ProjectBean project = projectDao.findProjectByIdForOwner(projectId, ownerUserId);
            if (project == null || !"INVITE_ONLY".equals(project.getVisibility())) {
                response.sendRedirect(request.getContextPath() + "/owner/requests?inviteSent=0");
                return;
            }
            UserProfileBean sponsor = userProfileDao.findById(sponsorUserId);
            if (sponsor == null || !"SPONSOR".equalsIgnoreCase(sponsor.getRole())) {
                response.sendRedirect(request.getContextPath() + "/owner/requests?inviteSent=0");
                return;
            }
            if (sponsorshipRequestDao.existsByProjectAndSponsor(projectId, sponsorUserId)) {
                response.sendRedirect(request.getContextPath() + "/owner/requests?inviteSent=0");
                return;
            }
            sponsorshipRequestDao.createOwnerInvite(projectId, sponsorUserId, message);
            response.sendRedirect(request.getContextPath() + "/owner/requests?inviteSent=1");
        } catch (SQLException ex) {
            throw new ServletException("Unable to send invite", ex);
        }
    }

    private List<ProjectBean> findInviteProjects(long userId) throws SQLException {
        return projectDao.findProjectsByOwnerId(userId, new ProjectDao.MyProjectFilter(null, null, null, "INVITE_ONLY"));
    }

    private UserProfileBean requireOwnerProfile(Long userId, HttpServletResponse response) throws IOException, ServletException {
        try {
            UserProfileBean profile = userProfileDao.findById(userId);
            if (profile == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "User profile not found.");
                return null;
            }
            if (!"OWNER".equalsIgnoreCase(profile.getRole()) && !"ADMIN".equalsIgnoreCase(profile.getRole())) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access restricted to owner and admin accounts.");
                return null;
            }
            return profile;
        } catch (SQLException ex) {
            throw new ServletException("Unable to load owner profile", ex);
        }
    }

    private String normalizeState(String state) {
        if (InputValidator.isBlank(state)) {
            return null;
        }
        String normalized = state.trim().toUpperCase();
        return STATE_OPTIONS_SET.contains(normalized) ? normalized : null;
    }

    private String normalizeAction(String action) {
        if (InputValidator.isBlank(action)) {
            return null;
        }
        String normalized = action.trim().toUpperCase();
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
