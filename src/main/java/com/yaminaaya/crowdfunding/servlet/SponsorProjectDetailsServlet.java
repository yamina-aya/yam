package com.yaminaaya.crowdfunding.servlet;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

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

public class SponsorProjectDetailsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final UserProfileDao userProfileDao = new UserProfileDao();
    private final ProjectDao projectDao = new ProjectDao();
    private final SponsorshipRequestDao sponsorshipRequestDao = new SponsorshipRequestDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long userId = getAuthenticatedUserId(request);
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        UserProfileBean profile = requireSponsorProfile(userId, response);
        if (profile == null) {
            return;
        }

        Long projectId = parseProjectId(request.getParameter("id"));
        if (projectId == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Project id is required.");
            return;
        }

        ProjectBean project = loadProjectForSponsor(projectId, userId, response);
        if (project == null) {
            return;
        }

        request.setAttribute("project", project);
        request.setAttribute("currencyOptions", CurrencyOptions.OPTIONS);
        request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
        request.getRequestDispatcher("/WEB-INF/views/sponsor-project-details.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long userId = getAuthenticatedUserId(request);
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        UserProfileBean profile = requireSponsorProfile(userId, response);
        if (profile == null) {
            return;
        }
        if (!CsrfTokenUtil.isValid(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token.");
            return;
        }

        request.setCharacterEncoding("UTF-8");
        Long projectId = parseProjectId(request.getParameter("projectId"));
        if (projectId == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Project id is required.");
            return;
        }

        ProjectBean project = loadProjectForSponsor(projectId, userId, response);
        if (project == null) {
            return;
        }

        String offeredAmountRaw = trim(request.getParameter("offeredAmount"));
        String message = trim(request.getParameter("message"));
        List<String> errors = validateRequestInput(offeredAmountRaw, message);

        BigDecimal offeredAmount = null;
        if (errors.isEmpty() && !InputValidator.isBlank(offeredAmountRaw)) {
            offeredAmount = new BigDecimal(offeredAmountRaw);
        }

        if (errors.isEmpty()) {
            try {
                if (projectDao.isOwnerOfProject(projectId, userId)) {
                    errors.add("You cannot sponsor your own project.");
                } else {
                    if ("INVITE_ONLY".equals(project.getVisibility())) {
                        errors.add("Use My Sponsored Projects to agree or disagree with your invite.");
                    } else {
                        SponsorshipRequestBean existing = sponsorshipRequestDao.findByProjectAndSponsor(projectId, userId);
                        if (existing != null) {
                            if ("OWNER_INVITE".equals(existing.getRequestType())) {
                                errors.add("You were invited to this project. Respond from My Sponsored Projects.");
                            } else {
                                errors.add("You already sent a sponsorship request for this project.");
                            }
                        }
                    }
                }
            } catch (SQLException ex) {
                throw new ServletException("Unable to validate sponsorship request", ex);
            }
        }

        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            request.setAttribute("project", project);
            request.setAttribute("offeredAmount", offeredAmountRaw);
            request.setAttribute("message", message);
            request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
            request.getRequestDispatcher("/WEB-INF/views/sponsor-project-details.jsp").forward(request, response);
            return;
        }

        try {
            sponsorshipRequestDao.createRequest(projectId, userId, offeredAmount, message);
        } catch (SQLException ex) {
            throw new ServletException("Unable to submit sponsorship request", ex);
        }
        response.sendRedirect(request.getContextPath() + "/sponsor/project/details?id=" + projectId + "&requested=1");
    }

    private List<String> validateRequestInput(String offeredAmountRaw, String message) {
        List<String> errors = new ArrayList<>();
        if (!InputValidator.isBlank(offeredAmountRaw)) {
            try {
                BigDecimal amount = new BigDecimal(offeredAmountRaw);
                if (amount.signum() < 0) {
                    errors.add("Offered amount cannot be negative.");
                }
                if (amount.scale() > 2) {
                    errors.add("Offered amount can have at most 2 decimal places.");
                }
            } catch (NumberFormatException ex) {
                errors.add("Offered amount must be a valid number.");
            }
        }
        if (!InputValidator.isBlank(message) && message.length() > 5000) {
            errors.add("Message must be at most 5000 characters.");
        }
        return errors;
    }

    private ProjectBean loadProjectForSponsor(long projectId, long sponsorUserId, HttpServletResponse response)
            throws IOException, ServletException {
        try {
            ProjectBean project = projectDao.findProjectByIdForSponsor(projectId, sponsorUserId);
            if (project == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Project not found.");
                return null;
            }
            return project;
        } catch (SQLException ex) {
            throw new ServletException("Unable to load project details", ex);
        }
    }

    private UserProfileBean requireSponsorProfile(Long userId, HttpServletResponse response) throws IOException, ServletException {
        try {
            UserProfileBean profile = userProfileDao.findById(userId);
            if (profile == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "User profile not found.");
                return null;
            }
            if (!"SPONSOR".equalsIgnoreCase(profile.getRole())) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Sponsor area is available only for sponsor accounts.");
                return null;
            }
            return profile;
        } catch (SQLException ex) {
            throw new ServletException("Unable to load sponsor profile", ex);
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

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
