package com.yaminaaya.crowdfunding.servlet;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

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

public class ProjectDashboardServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private static final Set<String> ALLOWED_ROLES = Set.of("OWNER", "SPONSOR", "ADMIN");
    private static final List<String> STATUS_OPTIONS = List.of("DRAFT", "ACTIVE", "CLOSED", "ARCHIVED");
    private static final Set<String> STATUS_OPTIONS_SET = Set.copyOf(STATUS_OPTIONS);
    private static final List<String> PROJECT_TYPE_OPTIONS = List.of(
            "Technology", "Agriculture", "Education", "Health", "Environment", "Arts", "Social Impact", "Other"
    );
    private static final Set<String> PROJECT_TYPE_OPTIONS_SET = Set.copyOf(PROJECT_TYPE_OPTIONS);
    private static final List<String> PROJECT_CATEGORY_OPTIONS = List.of(
            "FinTech", "EdTech", "HealthTech", "Clean Energy", "E-Commerce", "Food", "Construction", "Community", "Other"
    );
    private static final Set<String> PROJECT_CATEGORY_OPTIONS_SET = Set.copyOf(PROJECT_CATEGORY_OPTIONS);
    private static final List<String> REGION_OPTIONS = List.of(
            "Adrar", "Chlef", "Laghouat", "Oum El Bouaghi", "Batna", "Bejaia", "Biskra", "Bechar", "Blida", "Bouira",
            "Tamanrasset", "Tebessa", "Tlemcen", "Tiaret", "Tizi Ouzou", "Algiers", "Djelfa", "Jijel", "Setif", "Saida",
            "Skikda", "Sidi Bel Abbes", "Annaba", "Guelma", "Constantine", "Medea", "Mostaganem", "M'Sila", "Mascara", "Ouargla",
            "Oran", "El Bayadh", "Illizi", "Bordj Bou Arreridj", "Boumerdes", "El Tarf", "Tindouf", "Tissemsilt", "El Oued", "Khenchela",
            "Souk Ahras", "Tipaza", "Mila", "Ain Defla", "Naama", "Ain Temouchent", "Ghardaia", "Relizane", "El M'Ghair", "El Menia",
            "Ouled Djellal", "Bordj Baji Mokhtar", "Beni Abbes", "Timimoun", "Touggourt", "Djanet", "In Salah", "In Guezzam"
    );
    private static final Set<String> REGION_OPTIONS_SET = Set.copyOf(REGION_OPTIONS);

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

        UserProfileBean profile;
        try {
            profile = userProfileDao.findById(userId);
        } catch (SQLException ex) {
            throw new ServletException("Unable to load user profile", ex);
        }
        if (profile == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "User profile not found.");
            return;
        }

        String role = profile.getRole() == null ? null : profile.getRole().toUpperCase();
        if (role == null || !ALLOWED_ROLES.contains(role)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "You are not allowed to access this dashboard.");
            return;
        }

        FilterInput filterInput = buildFilterInput(request);
        List<String> errors = filterInput.validate();
        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
        }

        ProjectDao.ProjectFilter filter = filterInput.toFilter();
        try {
            List<ProjectBean> projects = projectDao.findPublicProjects(filter);
            request.setAttribute("projects", projects);
        } catch (SQLException ex) {
            throw new ServletException("Unable to load projects", ex);
        }

        request.setAttribute("statusOptions", STATUS_OPTIONS);
        request.setAttribute("projectTypeOptions", PROJECT_TYPE_OPTIONS);
        request.setAttribute("projectCategoryOptions", PROJECT_CATEGORY_OPTIONS);
        request.setAttribute("currencyOptions", CurrencyOptions.OPTIONS);
        request.setAttribute("regionOptions", REGION_OPTIONS);
        request.setAttribute("query", filterInput.query);
        request.setAttribute("ownerUsername", filterInput.ownerUsername);
        request.setAttribute("projectType", filterInput.projectType);
        request.setAttribute("projectCategory", filterInput.projectCategory);
        request.setAttribute("region", filterInput.region);
        request.setAttribute("status", filterInput.status);
        request.setAttribute("budgetMin", filterInput.budgetMinRaw);
        request.setAttribute("budgetMax", filterInput.budgetMaxRaw);
        request.setAttribute("filterExpanded", !errors.isEmpty() || filterInput.hasAnyInput());
        request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
        request.getRequestDispatcher("/WEB-INF/views/project-dashboard.jsp").forward(request, response);
    }

    private FilterInput buildFilterInput(HttpServletRequest request) {
        String query = trim(request.getParameter("query"));
        String ownerUsername = trim(request.getParameter("ownerUsername"));
        String projectType = trim(request.getParameter("projectType"));
        String projectCategory = trim(request.getParameter("projectCategory"));
        String region = trim(request.getParameter("region"));
        String status = trim(request.getParameter("status"));
        String budgetMinRaw = trim(request.getParameter("budgetMin"));
        String budgetMaxRaw = trim(request.getParameter("budgetMax"));

        return new FilterInput(query, ownerUsername, projectType, projectCategory, region, status, budgetMinRaw, budgetMaxRaw);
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

    private static final class FilterInput {
        private final String query;
        private final String ownerUsername;
        private final String projectType;
        private final String projectCategory;
        private final String region;
        private final String status;
        private final String budgetMinRaw;
        private final String budgetMaxRaw;

        private FilterInput(String query, String ownerUsername, String projectType, String projectCategory,
                            String region, String status, String budgetMinRaw, String budgetMaxRaw) {
            this.query = query;
            this.ownerUsername = ownerUsername;
            this.projectType = projectType;
            this.projectCategory = projectCategory;
            this.region = region;
            this.status = status;
            this.budgetMinRaw = budgetMinRaw;
            this.budgetMaxRaw = budgetMaxRaw;
        }

        private List<String> validate() {
            List<String> errors = new ArrayList<>();
            if (!InputValidator.isBlank(projectType) && !PROJECT_TYPE_OPTIONS_SET.contains(projectType)) {
                errors.add("Type filter is invalid.");
            }
            if (!InputValidator.isBlank(projectCategory) && !PROJECT_CATEGORY_OPTIONS_SET.contains(projectCategory)) {
                errors.add("Category filter is invalid.");
            }
            if (!InputValidator.isBlank(region) && !REGION_OPTIONS_SET.contains(region)) {
                errors.add("Region filter is invalid.");
            }
            if (!InputValidator.isBlank(status) && !STATUS_OPTIONS_SET.contains(status)) {
                errors.add("Status filter is invalid.");
            }

            BigDecimal min = parseMoney(budgetMinRaw, "Minimum budget", errors);
            BigDecimal max = parseMoney(budgetMaxRaw, "Maximum budget", errors);
            if (min != null && max != null && min.compareTo(max) > 0) {
                errors.add("Minimum budget cannot be greater than maximum budget.");
            }
            return errors;
        }

        private ProjectDao.ProjectFilter toFilter() {
            BigDecimal min = parseMoneySilently(budgetMinRaw);
            BigDecimal max = parseMoneySilently(budgetMaxRaw);
            String normalizedType = InputValidator.isBlank(projectType) ? null : projectType;
            if (normalizedType != null && !PROJECT_TYPE_OPTIONS_SET.contains(normalizedType)) {
                normalizedType = null;
            }
            String normalizedCategory = InputValidator.isBlank(projectCategory) ? null : projectCategory;
            if (normalizedCategory != null && !PROJECT_CATEGORY_OPTIONS_SET.contains(normalizedCategory)) {
                normalizedCategory = null;
            }
            String normalizedRegion = InputValidator.isBlank(region) ? null : region;
            if (normalizedRegion != null && !REGION_OPTIONS_SET.contains(normalizedRegion)) {
                normalizedRegion = null;
            }
            String normalizedStatus = InputValidator.isBlank(status) ? null : status;
            if (normalizedStatus != null && !STATUS_OPTIONS_SET.contains(normalizedStatus)) {
                normalizedStatus = null;
            }
            return new ProjectDao.ProjectFilter(query, normalizedType, normalizedCategory, normalizedRegion, normalizedStatus, ownerUsername, min, max);
        }

        private boolean hasAnyInput() {
            return !InputValidator.isBlank(query)
                    || !InputValidator.isBlank(ownerUsername)
                    || !InputValidator.isBlank(projectType)
                    || !InputValidator.isBlank(projectCategory)
                    || !InputValidator.isBlank(region)
                    || !InputValidator.isBlank(status)
                    || !InputValidator.isBlank(budgetMinRaw)
                    || !InputValidator.isBlank(budgetMaxRaw);
        }

        private BigDecimal parseMoney(String value, String fieldName, List<String> errors) {
            if (InputValidator.isBlank(value)) {
                return null;
            }
            try {
                BigDecimal parsed = new BigDecimal(value);
                if (parsed.signum() < 0) {
                    errors.add(fieldName + " cannot be negative.");
                    return null;
                }
                return parsed;
            } catch (NumberFormatException ex) {
                errors.add(fieldName + " must be a valid number.");
                return null;
            }
        }

        private BigDecimal parseMoneySilently(String value) {
            if (InputValidator.isBlank(value)) {
                return null;
            }
            try {
                BigDecimal parsed = new BigDecimal(value);
                return parsed.signum() < 0 ? null : parsed;
            } catch (NumberFormatException ex) {
                return null;
            }
        }
    }
}
