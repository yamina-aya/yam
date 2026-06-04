package com.yaminaaya.crowdfunding.servlet;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.yaminaaya.crowdfunding.dao.AuthDao;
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

public class ProjectCreateServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final int MAX_DECIMAL_PLACES = 2;
    private static final int FIRST_ADDITIONAL_OWNER_SLOT = 2;
    private static final int MAX_SHARED_TEAM_SIZE = 10;
    private static final int MIN_SHARED_TEAM_SIZE = FIRST_ADDITIONAL_OWNER_SLOT;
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
    private final AuthDao authDao = new AuthDao();
    private final ProjectDao projectDao = new ProjectDao();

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
            request.setAttribute("ownerUsername", profile.getUsername());
        } catch (SQLException ex) {
            throw new ServletException("Unable to load owner profile", ex);
        }

        setFormOptions(request);
        request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
        request.getRequestDispatcher("/WEB-INF/views/project-create.jsp").forward(request, response);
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

        String projectName = trim(request.getParameter("projectName"));
        String projectDescription = trim(request.getParameter("projectDescription"));
        String projectType = trim(request.getParameter("projectType"));
        String projectCategory = trim(request.getParameter("projectCategory"));
        String estimatedBudget = trim(request.getParameter("estimatedBudget"));
        String currency = normalizeCurrency(request.getParameter("currency"));
        String region = trim(request.getParameter("region"));
        String targetDate = trim(request.getParameter("targetDate"));
        String sharedProject = request.getParameter("sharedProject");
        String minContribution = trim(request.getParameter("minContribution"));
        String maxContribution = trim(request.getParameter("maxContribution"));
        String fundingModel = trim(request.getParameter("fundingModel"));
        String visibility = trim(request.getParameter("visibility"));
        String contactPreference = trim(request.getParameter("contactPreference"));
        String websiteUrl = trim(request.getParameter("websiteUrl"));
        String repoUrl = trim(request.getParameter("repoUrl"));
        String tags = trim(request.getParameter("tags"));
        String teamSize = trim(request.getParameter("teamSize"));

        UserProfileBean profile;
        try {
            profile = userProfileDao.findById(userId);
            if (profile == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "User profile not found.");
                return;
            }
            request.setAttribute("ownerUsername", profile.getUsername());
        } catch (SQLException ex) {
            throw new ServletException("Unable to load owner profile", ex);
        }

        Integer sharedTeamSize = parseTeamSize(teamSize);

        List<String> errors = validate(projectName, projectDescription, projectType, projectCategory, estimatedBudget, currency,
                region, targetDate, sharedProject, minContribution, maxContribution, fundingModel, visibility,
                contactPreference, websiteUrl, repoUrl, tags, sharedTeamSize);

        if (errors.isEmpty()) {
            try {
                if (projectDao.titleExists(projectName)) {
                    errors.add("Project name is already taken.");
                }
            } catch (SQLException ex) {
                throw new ServletException("Unable to validate project name uniqueness", ex);
            }
        }

        List<SharedOwnerInput> sharedOwners = collectSharedOwners(request, sharedTeamSize);
        validateSharedOwners(sharedProject, sharedTeamSize, sharedOwners, errors);

        List<Long> additionalOwnerIds = new ArrayList<>();
        if (errors.isEmpty() && "on".equals(sharedProject)) {
            try {
                additionalOwnerIds = resolveAdditionalOwnerIds(profile.getUsername(), sharedOwners, errors);
            } catch (SQLException ex) {
                throw new ServletException("Unable to validate owner usernames", ex);
            }
        }

        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            restoreValues(request, sharedTeamSize);
            setFormOptions(request);
            request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
            request.getRequestDispatcher("/WEB-INF/views/project-create.jsp").forward(request, response);
            return;
        }

        ProjectBean project = buildProjectBean(projectName, projectDescription, projectType, projectCategory,
                estimatedBudget, currency, region, targetDate, minContribution, maxContribution,
                fundingModel, visibility, "on".equals(sharedProject), sharedTeamSize,
                contactPreference, websiteUrl, repoUrl, tags);

        try {
            projectDao.createProjectWithOwners(project, userId, additionalOwnerIds);
        } catch (SQLException ex) {
            errors.add("Unable to save the project right now. Please try again.");
            request.setAttribute("errors", errors);
            restoreValues(request, sharedTeamSize);
            setFormOptions(request);
            request.setAttribute("csrfToken", CsrfTokenUtil.getOrCreateToken(request));
            request.getRequestDispatcher("/WEB-INF/views/project-create.jsp").forward(request, response);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/project/create?created=1");
    }

    private void setFormOptions(HttpServletRequest request) {
        request.setAttribute("projectTypeOptions", PROJECT_TYPE_OPTIONS);
        request.setAttribute("projectCategoryOptions", PROJECT_CATEGORY_OPTIONS);
        request.setAttribute("currencyOptions", CurrencyOptions.OPTIONS);
        request.setAttribute("regionOptions", REGION_OPTIONS);
        request.setAttribute("firstAdditionalOwnerSlot", FIRST_ADDITIONAL_OWNER_SLOT);
        request.setAttribute("minSharedTeamSize", MIN_SHARED_TEAM_SIZE);
        request.setAttribute("maxSharedTeamSize", MAX_SHARED_TEAM_SIZE);
    }

    private ProjectBean buildProjectBean(String projectName, String projectDescription, String projectType, String projectCategory,
                                         String estimatedBudget, String currency, String region, String targetDate,
                                         String minContribution, String maxContribution, String fundingModel,
                                         String visibility, boolean sharedProject, Integer sharedTeamSize,
                                         String contactPreference, String websiteUrl, String repoUrl, String tags) {
        ProjectBean bean = new ProjectBean();
        bean.setTitle(projectName);
        bean.setDescription(projectDescription);
        bean.setType(projectType);
        bean.setCategory(projectCategory);
        bean.setEstimatedBudget(new BigDecimal(estimatedBudget));
        bean.setCurrency(currency);
        bean.setRegion(region);
        bean.setTargetDate(LocalDate.parse(targetDate));
        bean.setMinContribution(parseAmount(minContribution));
        bean.setMaxContribution(parseAmount(maxContribution));
        bean.setFundingModel(fundingModel);
        bean.setVisibility(visibility);
        bean.setSharedProject(sharedProject);
        bean.setTeamSize(sharedProject ? sharedTeamSize : null);
        bean.setContactPreference(contactPreference);
        bean.setWebsiteUrl(websiteUrl);
        bean.setRepositoryUrl(repoUrl);
        bean.setTags(tags);
        return bean;
    }

    private void restoreValues(HttpServletRequest request, Integer sharedTeamSize) {
        request.setAttribute("projectName", trim(request.getParameter("projectName")));
        request.setAttribute("projectDescription", trim(request.getParameter("projectDescription")));
        request.setAttribute("projectType", trim(request.getParameter("projectType")));
        request.setAttribute("projectCategory", trim(request.getParameter("projectCategory")));
        request.setAttribute("estimatedBudget", trim(request.getParameter("estimatedBudget")));
        request.setAttribute("currency", trim(request.getParameter("currency")));
        request.setAttribute("region", trim(request.getParameter("region")));
        request.setAttribute("targetDate", trim(request.getParameter("targetDate")));
        request.setAttribute("sharedProject", request.getParameter("sharedProject"));
        request.setAttribute("minContribution", trim(request.getParameter("minContribution")));
        request.setAttribute("maxContribution", trim(request.getParameter("maxContribution")));
        request.setAttribute("fundingModel", trim(request.getParameter("fundingModel")));
        request.setAttribute("visibility", trim(request.getParameter("visibility")));
        request.setAttribute("contactPreference", trim(request.getParameter("contactPreference")));
        request.setAttribute("websiteUrl", trim(request.getParameter("websiteUrl")));
        request.setAttribute("repoUrl", trim(request.getParameter("repoUrl")));
        request.setAttribute("tags", trim(request.getParameter("tags")));
        request.setAttribute("teamSize", trim(request.getParameter("teamSize")));

        if (sharedTeamSize != null) {
            request.setAttribute("teamSizeInt", sharedTeamSize);
            for (int slot = FIRST_ADDITIONAL_OWNER_SLOT; slot <= sharedTeamSize; slot++) {
                request.setAttribute("ownerUsername_" + slot, trim(request.getParameter("ownerUsername_" + slot)));
            }
        }
    }

    private List<String> validate(String projectName, String projectDescription, String projectType, String projectCategory,
                                  String estimatedBudget, String currency, String region, String targetDate,
                                  String sharedProject, String minContribution, String maxContribution,
                                  String fundingModel, String visibility, String contactPreference,
                                  String websiteUrl, String repoUrl, String tags, Integer sharedTeamSize) {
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
                if (date.isBefore(LocalDate.now())) {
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

        if ("on".equals(sharedProject)) {
            if (sharedTeamSize == null) {
                errors.add("Team size is required for shared projects and must be a valid integer.");
            } else if (sharedTeamSize < MIN_SHARED_TEAM_SIZE || sharedTeamSize > MAX_SHARED_TEAM_SIZE) {
                errors.add("Team size for shared projects must be between " + MIN_SHARED_TEAM_SIZE + " and " + MAX_SHARED_TEAM_SIZE + ".");
            }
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

    private Integer parseTeamSize(String value) {
        if (InputValidator.isBlank(value)) {
            return null;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private List<SharedOwnerInput> collectSharedOwners(HttpServletRequest request, Integer teamSize) {
        List<SharedOwnerInput> owners = new ArrayList<>();
        if (teamSize == null || teamSize < MIN_SHARED_TEAM_SIZE) {
            return owners;
        }
        // Slot 1 is the primary owner (current authenticated user).
        for (int slot = FIRST_ADDITIONAL_OWNER_SLOT; slot <= teamSize; slot++) {
            owners.add(new SharedOwnerInput(
                    slot,
                    trim(request.getParameter("ownerUsername_" + slot))
            ));
        }
        return owners;
    }

    private void validateSharedOwners(String sharedProject, Integer teamSize, List<SharedOwnerInput> owners, List<String> errors) {
        if (!"on".equals(sharedProject)) {
            return;
        }
        if (teamSize == null || teamSize < MIN_SHARED_TEAM_SIZE || teamSize > MAX_SHARED_TEAM_SIZE) {
            return;
        }

        for (SharedOwnerInput owner : owners) {
            if (InputValidator.isBlank(owner.username)) {
                errors.add("Owner slot " + owner.slot + ": username is required.");
            } else if (!InputValidator.isValidUsername(owner.username)) {
                errors.add("Owner slot " + owner.slot + ": username must be between 3 and 50 characters.");
            }
        }
    }

    private List<Long> resolveAdditionalOwnerIds(String primaryOwnerUsername, List<SharedOwnerInput> owners, List<String> errors)
            throws SQLException {
        List<Long> ownerIds = new ArrayList<>();
        Set<String> seenUsernames = new HashSet<>();
        Set<Long> seenIds = new HashSet<>();

        for (SharedOwnerInput owner : owners) {
            if (InputValidator.isBlank(owner.username)) {
                continue;
            }

            String normalizedUsername = owner.username.trim();
            String lowerUsername = normalizedUsername.toLowerCase(Locale.ROOT);

            String primaryOwnerUsernameLower = primaryOwnerUsername.toLowerCase(Locale.ROOT);
            if (lowerUsername.equals(primaryOwnerUsernameLower)) {
                errors.add("Owner slot " + owner.slot + ": username '" + normalizedUsername + "' is the current owner and cannot be added again.");
                continue;
            }

            if (!seenUsernames.add(lowerUsername)) {
                errors.add("Owner slot " + owner.slot + ": username '" + normalizedUsername + "' is duplicated.");
                continue;
            }

            UserProfileBean matchedUser = authDao.findByUsername(normalizedUsername);
            if (matchedUser == null) {
                errors.add("Owner slot " + owner.slot + ": username '" + normalizedUsername + "' does not exist.");
                continue;
            }

            if (!seenIds.add(matchedUser.getId())) {
                errors.add("Owner slot " + owner.slot + ": username '" + normalizedUsername + "' is duplicated.");
                continue;
            }

            ownerIds.add(matchedUser.getId());
        }

        return ownerIds;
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
                errors.add(fieldName + " cannot have more than 2 decimal places.");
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

    private static final class SharedOwnerInput {
        private final int slot;
        private final String username;

        private SharedOwnerInput(int slot, String username) {
            this.slot = slot;
            this.username = username;
        }
    }
}
