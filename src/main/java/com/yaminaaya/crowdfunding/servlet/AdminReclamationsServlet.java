package com.yaminaaya.crowdfunding.servlet;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.yaminaaya.crowdfunding.dao.AdminReclamationDao;
import com.yaminaaya.crowdfunding.dao.UserProfileDao;
import com.yaminaaya.crowdfunding.model.ReclamationBean;
import com.yaminaaya.crowdfunding.model.UserProfileBean;
import com.yaminaaya.crowdfunding.util.CsrfTokenUtil;
import com.yaminaaya.crowdfunding.util.EmailService;
import com.yaminaaya.crowdfunding.util.InputValidator;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class AdminReclamationsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Set<String> ALLOWED_STATUSES = Set.of("IN_PROGRESS", "RESOLVED", "REJECTED");

    private final UserProfileDao userProfileDao = new UserProfileDao();
    private final AdminReclamationDao adminReclamationDao = new AdminReclamationDao();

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

        String reclamationIdRaw = trim(request.getParameter("reclamationId"));
        try {
            if (!InputValidator.isBlank(reclamationIdRaw)) {
                long reclamationId = Long.parseLong(reclamationIdRaw);
                if (reclamationId <= 0) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Complaint id is invalid.");
                    return;
                }
                ReclamationBean reclamation = adminReclamationDao.findById(reclamationId);
                if (reclamation == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "Complaint not found.");
                    return;
                }
                request.setAttribute("reclamation", reclamation);
                request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
                request.getRequestDispatcher("/WEB-INF/views/admin-reclamation-detail.jsp").forward(request, response);
                return;
            }

            request.setAttribute("reclamations", adminReclamationDao.findAll());
            request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
            request.getRequestDispatcher("/WEB-INF/views/admin-reclamations.jsp").forward(request, response);
        } catch (NumberFormatException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Complaint id is invalid.");
        } catch (SQLException ex) {
            throw new ServletException("Unable to load complaints", ex);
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
        String reclamationIdRaw = trim(request.getParameter("reclamationId"));
        String adminReply = trim(request.getParameter("adminReply"));
        String status = trim(request.getParameter("status"));
        List<String> errors = new ArrayList<>();
        Long reclamationId = null;

        if (InputValidator.isBlank(reclamationIdRaw)) {
            errors.add("Complaint id is required.");
        } else {
            try {
                reclamationId = Long.parseLong(reclamationIdRaw);
                if (reclamationId <= 0) {
                    errors.add("Complaint id is invalid.");
                }
            } catch (NumberFormatException ex) {
                errors.add("Complaint id is invalid.");
            }
        }

        if (InputValidator.isBlank(adminReply) || adminReply.length() > 5000) {
            errors.add("Reply is required and must be at most 5000 characters.");
        }
        if (InputValidator.isBlank(status) || !ALLOWED_STATUSES.contains(status)) {
            errors.add("Status is invalid.");
        }

        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            request.setAttribute("reclamation", loadForValidationFailure(reclamationIdRaw, adminReply, status));
            request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
            request.getRequestDispatcher("/WEB-INF/views/admin-reclamation-detail.jsp").forward(request, response);
            return;
        }

        try {
            ReclamationBean target = adminReclamationDao.findById(reclamationId);
            if (target == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Complaint not found.");
                return;
            }
            if (!adminReclamationDao.reply(reclamationId, adminReply, status)) {
                
            	// Envoyer email à l'utilisateur qui a soumis la réclamation
            	try {
            	    ReclamationBean updated = adminReclamationDao.findById(reclamationId);
            	    if (updated != null) {
            	        // Récupérer l'email de l'utilisateur
            	        com.yaminaaya.crowdfunding.dao.UserProfileDao userDao = 
            	            new com.yaminaaya.crowdfunding.dao.UserProfileDao();
            	        com.yaminaaya.crowdfunding.model.UserProfileBean owner = 
            	            userDao.findById(updated.getOwnerUserId());
            	        if (owner != null && owner.getEmail() != null) {
            	            String subject = "[CrowdFunding] Réponse à votre réclamation : " + updated.getTitle();
            	            String body = "Votre réclamation a reçu une réponse.\n\n"
            	                    + "Titre   : " + updated.getTitle() + "\n"
            	                    + "Statut  : " + status + "\n"
            	                    + "Réponse : " + adminReply + "\n\n"
            	                    + "Connectez-vous pour voir les détails.";
            	            EmailService.send(owner.getEmail(), subject, body);
            	        }
            	    }
            	} catch (SQLException ignored) {}
            	
            	
            	response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unable to save the admin reply.");
                return;
            }
            response.sendRedirect(request.getContextPath() + "/admin/reclamations?success="
                    + URLEncoder.encode("Complaint reply saved successfully.", StandardCharsets.UTF_8));
        } catch (SQLException ex) {
            throw new ServletException("Unable to save admin reply", ex);
        }
    }

    private ReclamationBean buildFallbackReclamation(String reclamationIdRaw, String adminReply, String status) {
        ReclamationBean bean = new ReclamationBean();
        if (!InputValidator.isBlank(reclamationIdRaw)) {
            try {
                long id = Long.parseLong(reclamationIdRaw);
                if (id > 0) {
                    bean.setId(id);
                }
            } catch (NumberFormatException ignored) {
            }
        }
        bean.setAdminReply(adminReply);
        bean.setStatus(status);
        return bean;
    }

    private ReclamationBean loadForValidationFailure(String reclamationIdRaw, String adminReply, String status)
            throws ServletException {
        ReclamationBean bean = buildFallbackReclamation(reclamationIdRaw, adminReply, status);
        if (bean.getId() <= 0) {
            return bean;
        }
        try {
            ReclamationBean existing = adminReclamationDao.findById(bean.getId());
            if (existing == null) {
                return bean;
            }
            existing.setAdminReply(adminReply);
            existing.setStatus(status);
            return existing;
        } catch (SQLException ex) {
            throw new ServletException("Unable to load complaint details", ex);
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
