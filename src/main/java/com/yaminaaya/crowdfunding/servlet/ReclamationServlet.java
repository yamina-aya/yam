package com.yaminaaya.crowdfunding.servlet;
import com.yaminaaya.crowdfunding.util.EmailService;
import java.util.List;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.yaminaaya.crowdfunding.dao.AdminEmailDao;
import com.yaminaaya.crowdfunding.dao.AuthDao;
import com.yaminaaya.crowdfunding.dao.ProjectDao;
import com.yaminaaya.crowdfunding.dao.ReclamationDao;
import com.yaminaaya.crowdfunding.dao.UserProfileDao;
import com.yaminaaya.crowdfunding.model.ReclamationBean;
import com.yaminaaya.crowdfunding.model.UserProfileBean;
import com.yaminaaya.crowdfunding.util.CsrfTokenUtil;
import com.yaminaaya.crowdfunding.util.InputValidator;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;





import com.yaminaaya.crowdfunding.util.EmailService;
import java.util.List;
import com.yaminaaya.crowdfunding.util.EmailService;
import java.util.List;



import com.yaminaaya.crowdfunding.util.EmailService;
import java.util.List;




public class ReclamationServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final UserProfileDao userProfileDao = new UserProfileDao();

    private static final Set<String> CATEGORY_OPTIONS = Set.of(
            "USER_BEHAVIOR",
            "SPONSOR_ISSUE",
            "PROJECT_OWNER_ISSUE",
            "PROJECT_ISSUE",
            "APP_FUNCTIONALITY",
            "COMMUNITY_CONDUCT",
            "PAYMENT_ISSUE",
            "OTHER"
    );

    private static final Set<String> TARGET_TYPE_OPTIONS = Set.of(
            "USER",
            "PROJECT",
            "APPLICATION",
            "COMMUNITY",
            "OTHER"
    );

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long userId = getAuthenticatedUserId(request);
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        setRoleFlags(request, userId);
        loadPageData(request, userId);
        request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
        request.getRequestDispatcher("/WEB-INF/views/reclamation.jsp").forward(request, response);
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
        String category = trim(request.getParameter("category"));
        String targetType = trim(request.getParameter("targetType"));
        String targetUsername = trim(request.getParameter("targetUsername"));
        String targetProjectTitle = trim(request.getParameter("targetProjectTitle"));
        String title = trim(request.getParameter("title"));
        String description = trim(request.getParameter("description"));

        List<String> errors = validateReclamationFields(category, targetType, title, description);

        Long targetUserId = null;
        Long targetProjectId = null;

        if ("USER".equals(targetType)) {
            if (!InputValidator.isValidUsername(targetUsername)) {
                errors.add("Target username is required and must be between 3 and 50 characters.");
            } else {
                try {
                    UserProfileBean target = new AuthDao().findByUsername(targetUsername);
                    if (target == null) {
                        errors.add("Target username does not exist.");
                    } else {
                        targetUserId = target.getId();
                    }
                } catch (SQLException ex) {
                    throw new ServletException("Unable to validate target username", ex);
                }
            }
        }

        if ("PROJECT".equals(targetType)) {
            if (InputValidator.isBlank(targetProjectTitle) || targetProjectTitle.length() > 150) {
                errors.add("Target project title is required and must be at most 150 characters.");
            } else {
                try {
                    targetProjectId = new ProjectDao().findProjectIdByTitle(targetProjectTitle);
                    if (targetProjectId == null) {
                        errors.add("Target project title is invalid.");
                    }
                } catch (SQLException ex) {
                    throw new ServletException("Unable to validate target project title", ex);
                }
            }
        }

        if (!errors.isEmpty()) {
            preserveFormInputs(request);
            request.setAttribute("errors", errors);
            setRoleFlags(request, userId);
            loadPageData(request, userId);
            request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
            request.getRequestDispatcher("/WEB-INF/views/reclamation.jsp").forward(request, response);
            return;
        }

        ReclamationBean reclamation = new ReclamationBean();
        reclamation.setOwnerUserId(userId);
        reclamation.setCategory(category);
        reclamation.setTargetType(targetType);
        reclamation.setTargetUserId(targetUserId);
        reclamation.setTargetProjectId(targetProjectId);
        reclamation.setTitle(title);
        reclamation.setDescription(description);

        try {
            

        	
        	
        	new ReclamationDao().create(reclamation);

        	// Envoyer email aux admins
        	try {
        	    List<String> adminEmails = new AdminEmailDao().findAllAdminEmails();
        	    String subject = "[CrowdFunding] Nouvelle réclamation : " + reclamation.getTitle();
        	    String body = "Une nouvelle réclamation a été soumise.\n\n"
        	            + "Titre      : " + reclamation.getTitle() + "\n"
        	            + "Catégorie  : " + reclamation.getCategory() + "\n"
        	            + "Concerné   : " + reclamation.getTargetType() + "\n"
        	            + "Description: " + reclamation.getDescription() + "\n\n"
        	            + "Connectez-vous pour y répondre.";
        	    for (String adminEmail : adminEmails) {
        	        EmailService.send(adminEmail, subject, body);
        	    }
        	} catch (SQLException ignored) {}
        	
        	
        	
        	
        	
        } catch (SQLException ex) {
            errors.add("Unable to submit complaint right now. Please try again.");
            preserveFormInputs(request);
            request.setAttribute("errors", errors);
            setRoleFlags(request, userId);
            loadPageData(request, userId);
            request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
            request.getRequestDispatcher("/WEB-INF/views/reclamation.jsp").forward(request, response);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/reclamation?created=1");
    }

    private void loadPageData(HttpServletRequest request, Long userId) throws ServletException {
        try {
            request.setAttribute("reclamations", new ReclamationDao().findByOwnerUserId(userId));
            request.setAttribute("categoryOptions", CATEGORY_OPTIONS);
            request.setAttribute("targetTypeOptions", TARGET_TYPE_OPTIONS);
        } catch (SQLException ex) {
            throw new ServletException("Unable to load complaints data", ex);
        }
    }

    private List<String> validateReclamationFields(String category, String targetType, String title, String description) {
        List<String> errors = new ArrayList<>();
        if (InputValidator.isBlank(category) || !CATEGORY_OPTIONS.contains(category)) {
            errors.add("Category is required and must be selected from the list.");
        }
        if (InputValidator.isBlank(targetType) || !TARGET_TYPE_OPTIONS.contains(targetType)) {
            errors.add("Concerned side is required and must be selected from the list.");
        }
        if (InputValidator.isBlank(title) || title.length() > 150) {
            errors.add("Title is required and must be at most 150 characters.");
        }
        if (InputValidator.isBlank(description) || description.length() > 5000) {
            errors.add("Description is required and must be at most 5000 characters.");
        }
        return errors;
    }

    private void preserveFormInputs(HttpServletRequest request) {
        request.setAttribute("category", trim(request.getParameter("category")));
        request.setAttribute("targetType", trim(request.getParameter("targetType")));
        request.setAttribute("targetUsername", trim(request.getParameter("targetUsername")));
        request.setAttribute("targetProjectTitle", trim(request.getParameter("targetProjectTitle")));
        request.setAttribute("title", trim(request.getParameter("title")));
        request.setAttribute("description", trim(request.getParameter("description")));
    }

    private void setRoleFlags(HttpServletRequest request, Long userId) throws ServletException {
        try {
            UserProfileBean profile = userProfileDao.findById(userId);
            request.setAttribute("isSponsor", profile != null && "SPONSOR".equalsIgnoreCase(profile.getRole()));
        } catch (SQLException ex) {
            throw new ServletException("Unable to load user role for complaint page", ex);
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
