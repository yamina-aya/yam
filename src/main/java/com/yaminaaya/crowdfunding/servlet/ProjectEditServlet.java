package com.yaminaaya.crowdfunding.servlet;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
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

public class ProjectEditServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final int MAX_DECIMAL_PLACES = 2;
    private static final List<String> PROJECT_TYPE_OPTIONS = List.of(
            "Technology", "Agriculture", "Education", "Health", "Environment", "Arts", "Social Impact", "Other"
    );

    private static final List<String> PROJECT_CATEGORY_OPTIONS = List.of(
            "FinTech", "EdTech", "HealthTech", "Clean Energy", "E-Commerce", "Food", "Construction", "Community", "Other"
    );

    private static final List<String> REGION_OPTIONS = List.of(
            "Adrar", "Chlef", "Laghouat", "Oum El Bouaghi", "Batna", "Bejaia", "Biskra", "Bechar", "Blida", "Bouira",
            "Tamanrasset", "Tebessa", "Tlemcen", "Tiaret", "Tizi Ouzou", "Algiers", "Djelfa", "Jijel", "Setif", "Saida",
            "Skikda", "Sidi Bel Abbes", "Annaba", "Guelma", "Constantine", "Medea", "Mostaganem", "M'Sila", "Mascara", "Ouargla",
            "Oran", "El Bayadh", "Illizi", "Bordj Bou Arreridj", "Boumerdes", "El Tarf", "Tindouf", "Tissemsilt", "El Oued", "Khenchela",
            "Souk Ahras", "Tipaza", "Mila", "Ain Defla", "Naama", "Ain Temouchent", "Ghardaia", "Relizane", "El M'Ghair", "El Menia",
            "Ouled Djellal", "Bordj Baji Mokhtar", "Beni Abbes", "Timimoun", "Touggourt", "Djanet", "In Salah", "In Guezzam"
    );

    private static final Set<String> FUNDING_MODELS = Set.of("FLEXIBLE", "ALL_OR_NOTHING");
    private static final Set<String> VISIBILITY_OPTIONS = Set.of("PUBLIC", "PRIVATE", "INVITE_ONLY");
    private static final Set<String> CONTACT_PREFERENCES = Set.of("IN_APP_ONLY", "EMAIL_AFTER_AGREEMENT", "PHONE_AFTER_AGREEMENT");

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

        Long projectId = parseProjectId(request.getParameter("projectId"));
        if (projectId == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid project id.");
            return;
        }

        try {
            UserProfileBean profile = userProfileDao.findById(userId);
            if (profile == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "User profile not found.");
                return;
            }
            ProjectBean project = projectDao.findProjectByIdForOwner(projectId, userId);
            if (project == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Project not found.");
                return;
            }

            request.setAttribute("projectId", projectId);
            request.setAttribute("ownerUsername", profile.getUsername());
            setFormOptions(request);
            populateFormValues(request, project);
            request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
            request.getRequestDispatcher("/WEB-INF/views/project-edit.jsp").forward(request, response);
        } catch (SQLException ex) {
            throw new ServletException("Unable to load project for editing", ex);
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

        Long projectId = parseProjectId(request.getParameter("projectId"));
        if (projectId == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid project id.");
            return;
        }

        request.setCharacterEncoding("UTF-8");

        UserProfileBean profile;
        ProjectBean existingProject;
        try {
            profile = userProfileDao.findById(userId);
            if (profile == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "User profile not found.");
                return;
            }
            existingProject = projectDao.findProjectByIdForOwner(projectId, userId);
            if (existingProject == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Project not found.");
                return;
            }
        } catch (SQLException ex) {
            throw new ServletException("Unable to load project for editing", ex);
        }

        String projectName = trim(request.getParameter("projectName"));
        String projectDescription = trim(request.getParameter("projectDescription"));
        String projectType = trim(request.getParameter("projectType"));
        String projectCategory = trim(request.getParameter("projectCategory"));
        String estimatedBudget = trim(request.getParameter("estimatedBudget"));
        String currency = normalizeCurrency(request.getParameter("currency"));
        String region = trim(request.getParameter("region"));
        String targetDate = trim(request.getParameter("targetDate"));
        String minContribution = trim(request.getParameter("minContribution"));
        String maxContribution = trim(request.getParameter("maxContribution"));
        String fundingModel = trim(request.getParameter("fundingModel"));
        String visibility = trim(request.getParameter("visibility"));
        String contactPreference = trim(request.getParameter("contactPreference"));
        String websiteUrl = trim(request.getParameter("websiteUrl"));
        String repoUrl = trim(request.getParameter("repoUrl"));
        String tags = trim(request.getParameter("tags"));

        List<String> errors = validate(projectName, projectDescription, projectType, projectCategory, estimatedBudget, currency,
                region, targetDate, minContribution, maxContribution, fundingModel, visibility,
                contactPreference, websiteUrl, repoUrl, tags, existingProject.getTargetDate());

        if (errors.isEmpty()) {
            try {
                Long existingByTitle = projectDao.findProjectIdByTitle(projectName);
                if (existingByTitle != null && !existingByTitle.equals(projectId)) {
                    errors.add("Project name is already taken.");
                }
            } catch (SQLException ex) {
                throw new ServletException("Unable to validate project name uniqueness", ex);
            }
        }

        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            request.setAttribute("projectId", projectId);
            request.setAttribute("ownerUsername", profile.getUsername());
            restoreValues(request);
            setFormOptions(request);
            request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
            request.getRequestDispatcher("/WEB-INF/views/project-edit.jsp").forward(request, response);
            return;
        }

        ProjectBean project = new ProjectBean();
        project.setId(projectId);
        project.setTitle(projectName);
        project.setDescription(projectDescription);
        project.setType(projectType);
        project.setCategory(projectCategory);
        project.setEstimatedBudget(new BigDecimal(estimatedBudget));
        project.setCurrency(currency);
        project.setRegion(region);
        project.setTargetDate(LocalDate.parse(targetDate));
        project.setMinContribution(parseAmount(minContribution));
        project.setMaxContribution(parseAmount(maxContribution));
        project.setFundingModel(fundingModel);
        project.setVisibility(visibility);
        project.setContactPreference(contactPreference);
        project.setWebsiteUrl(websiteUrl);
        project.setRepositoryUrl(repoUrl);
        project.setTags(tags);

        try {
            if (!projectDao.updateProjectByOwner(project, userId)) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Project not found.");
                return;
            }
        } catch (SQLException ex) {
            errors.add("Unable to update the project right now. Please try again.");
            request.setAttribute("errors", errors);
            request.setAttribute("projectId", projectId);
            request.setAttribute("ownerUsername", profile.getUsername());
            restoreValues(request);
            setFormOptions(request);
            request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
            request.getRequestDispatcher("/WEB-INF/views/project-edit.jsp").forward(request, response);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/project/edit?projectId=" + projectId + "&updated=1");
    }

    private List<String> validate(String projectName, String projectDescription, String projectType, String projectCategory,
                                  String estimatedBudget, String currency, String region, String targetDate,
                                  String minContribution, String maxContribution, String fundingModel,
                                  String visibility, String contactPreference, String websiteUrl, String repoUrl,
                                  String tags, LocalDate existingTargetDate) {
        List<String> errors = new ArrayList<>();
        if (InputValidator.isBlank(projectName) || projectName.length() > 150) {
            errors.add("Project name is required and must be at most 150 characters.");
        }
        if (InputValidator.isBlank(projectDescription) || projectDescription.length() > 5000) {
            errors.add("Project description is required and must be at most 5000 characters.");
        }
        if (InputValidator.isBlank(projectType) || !PROJECT_TYPE_OPTIONS.contains(projectType)) {
            errors.add("Project type is required and must be selected from the list.");
        }
        if (InputValidator.isBlank(projectCategory) || !PROJECT_CATEGORY_OPTIONS.contains(projectCategory)) {
            errors.add("Project category is required and must be selected from the list.");
        }
        if (InputValidator.isBlank(currency) || !CurrencyOptions.SET.contains(currency)) {
            errors.add("Currency is required and must be selected from the list.");
        }
        if (InputValidator.isBlank(region) || !REGION_OPTIONS.contains(region)) {
            errors.add("Region is required and must be selected from the list.");
        }
        if (InputValidator.isBlank(targetDate)) {
            errors.add("Target date is required.");
        } else {
            try {
                LocalDate date = LocalDate.parse(targetDate);
                if (date.isBefore(LocalDate.now()) && !date.equals(existingTargetDate)) {
                    errors.add("Target date cannot be in the past.");
                }
            } catch (DateTimeParseException ex) {
                errors.add("Target date is invalid.");
            }
        }

        validateMoneyField(estimatedBudget, "Estimated budget", true, errors);
        validateMoneyField(minContribution, "Minimum contribution", false, errors);
        validateMoneyField(maxContribution, "Maximum contribution", false, errors);

        BigDecimal minContributionValue = parseAmount(minContribution);
        BigDecimal maxContributionValue = parseAmount(maxContribution);
        if (minContributionValue != null && maxContributionValue != null
                && minContributionValue.compareTo(maxContributionValue) > 0) {
            errors.add("Minimum contribution cannot be greater than maximum contribution.");
        }

        if (InputValidator.isBlank(fundingModel) || !FUNDING_MODELS.contains(fundingModel)) {
            errors.add("Funding model is required and must be selected from the list.");
        }
        if (InputValidator.isBlank(visibility) || !VISIBILITY_OPTIONS.contains(visibility)) {
            errors.add("Visibility is required and must be selected from the list.");
        }
        if (InputValidator.isBlank(contactPreference) || !CONTACT_PREFERENCES.contains(contactPreference)) {
            errors.add("Contact preference is required and must be selected from the list.");
        }
        if (!InputValidator.isBlank(tags) && tags.length() > 500) {
            errors.add("Tags must be at most 500 characters.");
        }
        if (!InputValidator.isBlank(websiteUrl) && websiteUrl.length() > 255) {
            errors.add("Website URL must be at most 255 characters.");
        }
        if (!InputValidator.isBlank(repoUrl) && repoUrl.length() > 255) {
            errors.add("Repository URL must be at most 255 characters.");
        }

        return errors;
    }

    private void setFormOptions(HttpServletRequest request) {
        request.setAttribute("projectTypeOptions", PROJECT_TYPE_OPTIONS);
        request.setAttribute("projectCategoryOptions", PROJECT_CATEGORY_OPTIONS);
        request.setAttribute("currencyOptions", CurrencyOptions.OPTIONS);
        request.setAttribute("regionOptions", REGION_OPTIONS);
    }

    private void populateFormValues(HttpServletRequest request, ProjectBean project) {
        request.setAttribute("projectName", project.getTitle());
        request.setAttribute("projectDescription", project.getDescription());
        request.setAttribute("projectType", project.getType());
        request.setAttribute("projectCategory", project.getCategory());
        request.setAttribute("estimatedBudget", asText(project.getEstimatedBudget()));
        request.setAttribute("currency", project.getCurrency());
        request.setAttribute("region", project.getRegion());
        request.setAttribute("targetDate", project.getTargetDate() == null ? null : project.getTargetDate().toString());
        request.setAttribute("minContribution", asText(project.getMinContribution()));
        request.setAttribute("maxContribution", asText(project.getMaxContribution()));
        request.setAttribute("fundingModel", project.getFundingModel());
        request.setAttribute("visibility", project.getVisibility());
        request.setAttribute("contactPreference", project.getContactPreference());
        request.setAttribute("websiteUrl", project.getWebsiteUrl());
        request.setAttribute("repoUrl", project.getRepositoryUrl());
        request.setAttribute("tags", project.getTags());
    }

    private void restoreValues(HttpServletRequest request) {
        request.setAttribute("projectName", trim(request.getParameter("projectName")));
        request.setAttribute("projectDescription", trim(request.getParameter("projectDescription")));
        request.setAttribute("projectType", trim(request.getParameter("projectType")));
        request.setAttribute("projectCategory", trim(request.getParameter("projectCategory")));
        request.setAttribute("estimatedBudget", trim(request.getParameter("estimatedBudget")));
        request.setAttribute("currency", trim(request.getParameter("currency")));
        request.setAttribute("region", trim(request.getParameter("region")));
        request.setAttribute("targetDate", trim(request.getParameter("targetDate")));
        request.setAttribute("minContribution", trim(request.getParameter("minContribution")));
        request.setAttribute("maxContribution", trim(request.getParameter("maxContribution")));
        request.setAttribute("fundingModel", trim(request.getParameter("fundingModel")));
        request.setAttribute("visibility", trim(request.getParameter("visibility")));
        request.setAttribute("contactPreference", trim(request.getParameter("contactPreference")));
        request.setAttribute("websiteUrl", trim(request.getParameter("websiteUrl")));
        request.setAttribute("repoUrl", trim(request.getParameter("repoUrl")));
        request.setAttribute("tags", trim(request.getParameter("tags")));
    }

    private void validateMoneyField(String value, String fieldName, boolean required, List<String> errors) {
        if (InputValidator.isBlank(value)) {
            if (required) {
                errors.add(fieldName + " is required.");
            }
            return;
        }
        try {
            BigDecimal amount = new BigDecimal(value);
            if (amount.scale() > MAX_DECIMAL_PLACES) {
                errors.add(fieldName + " cannot have more than " + MAX_DECIMAL_PLACES + " decimal places.");
            } else if (amount.signum() < 0) {
                errors.add(fieldName + " cannot be negative.");
            }
        } catch (NumberFormatException ex) {
            errors.add(fieldName + " must be a valid number.");
        }
    }

    private BigDecimal parseAmount(String value) {
        if (InputValidator.isBlank(value)) {
            return null;
        }
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private String asText(BigDecimal value) {
        return value == null ? null : value.toPlainString();
    }

    private Long parseProjectId(String rawProjectId) {
        if (InputValidator.isBlank(rawProjectId)) {
            return null;
        }
        try {
            long parsed = Long.parseLong(rawProjectId.trim());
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

    private String normalizeCurrency(String value) {
        String trimmed = trim(value);
        return trimmed == null ? null : trimmed.toUpperCase(Locale.ROOT);
    }
}
