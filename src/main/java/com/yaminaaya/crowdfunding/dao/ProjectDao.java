package com.yaminaaya.crowdfunding.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.yaminaaya.crowdfunding.model.ProjectBean;
import com.yaminaaya.crowdfunding.util.DbConnectionProvider;

public class ProjectDao {

    public boolean titleExists(String title) throws SQLException {
        String sql = "SELECT 1 FROM projects WHERE title = ?";
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public Long findProjectIdByTitle(String title) throws SQLException {
        String sql = "SELECT id FROM projects WHERE LOWER(title) = LOWER(?)";
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return rs.getLong("id");
            }
        }
    }

    public long createProjectWithOwners(ProjectBean project, long primaryOwnerId, List<Long> additionalOwnerIds) throws SQLException {
        String projectSql = "INSERT INTO projects (title, type, category, description, budget, currency, "
                + "region, target_date, min_contribution, max_contribution, funding_model, visibility, shared_project, "
                + "team_size, contact_preference, website_url, repository_url, tags, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'DRAFT')";

        String ownerSql = "INSERT INTO project_owners (project_id, user_id) VALUES (?, ?)";

        try (Connection conn = DbConnectionProvider.getConnection()) {
            conn.setAutoCommit(false);
            try {
                long projectId;
                try (PreparedStatement projectPs = conn.prepareStatement(projectSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                    projectPs.setString(1, project.getTitle());
                    projectPs.setString(2, project.getType());
                    projectPs.setString(3, project.getCategory());
                    projectPs.setString(4, project.getDescription());
                    projectPs.setBigDecimal(5, project.getEstimatedBudget());
                    projectPs.setString(6, project.getCurrency());
                    projectPs.setString(7, project.getRegion());
                    projectPs.setDate(8, Date.valueOf(project.getTargetDate()));
                    projectPs.setBigDecimal(9, project.getMinContribution());
                    projectPs.setBigDecimal(10, project.getMaxContribution());
                    projectPs.setString(11, project.getFundingModel());
                    projectPs.setString(12, project.getVisibility());
                    projectPs.setBoolean(13, project.isSharedProject());
                    if (project.getTeamSize() == null) {
                        projectPs.setNull(14, java.sql.Types.INTEGER);
                    } else {
                        projectPs.setInt(14, project.getTeamSize());
                    }
                    projectPs.setString(15, project.getContactPreference());
                    projectPs.setString(16, project.getWebsiteUrl());
                    projectPs.setString(17, project.getRepositoryUrl());
                    projectPs.setString(18, project.getTags());

                    int updated = projectPs.executeUpdate();
                    if (updated != 1) {
                        throw new SQLException("Project creation failed");
                    }

                    try (ResultSet keys = projectPs.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Project creation did not return generated key");
                        }
                        projectId = keys.getLong(1);
                    }
                }

                Set<Long> ownerIds = new LinkedHashSet<>();
                ownerIds.add(primaryOwnerId);
                if (additionalOwnerIds != null) {
                    ownerIds.addAll(additionalOwnerIds);
                }

                try (PreparedStatement ownerPs = conn.prepareStatement(ownerSql)) {
                    for (Long ownerId : ownerIds) {
                        ownerPs.setLong(1, projectId);
                        ownerPs.setLong(2, ownerId);
                        ownerPs.addBatch();
                    }
                    ownerPs.executeBatch();
                }

                conn.commit();
                return projectId;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<ProjectBean> findPublicProjects(ProjectFilter filter) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT p.id, p.title, p.type, p.category, p.description, p.budget, p.currency, p.region, p.target_date, "
                        + "p.funding_model, p.visibility, p.tags, p.status, "
                        + "GROUP_CONCAT(DISTINCT u.username ORDER BY u.username SEPARATOR ', ') AS owner_usernames "
                        + "FROM projects p "
                        + "LEFT JOIN project_owners po ON po.project_id = p.id "
                        + "LEFT JOIN users u ON u.id = po.user_id "
                        + "WHERE p.visibility = 'PUBLIC'"
        );
        List<Object> params = new ArrayList<>();

        appendLikeFilter(sql, params, "p.title", filter.titleKeyword);
        appendLikeFilter(sql, params, "p.type", filter.type);
        appendLikeFilter(sql, params, "p.category", filter.category);
        appendLikeFilter(sql, params, "p.region", filter.region);
        appendExactFilter(sql, params, "p.status", filter.status);
        appendOwnerUsernameFilter(sql, params, filter.ownerUsername);
        appendBudgetMinFilter(sql, params, filter.budgetMin);
        appendBudgetMaxFilter(sql, params, filter.budgetMax);

        sql.append(" GROUP BY p.id, p.title, p.type, p.category, p.description, p.budget, p.currency, p.region, p.target_date, ")
                .append("p.funding_model, p.visibility, p.tags, p.status ")
                .append("ORDER BY p.created_at DESC, p.id DESC");

        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            bindParameters(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<ProjectBean> projects = new ArrayList<>();
                while (rs.next()) {
                    projects.add(mapProject(rs));
                }
                return projects;
            }
        }
    }

    public List<ProjectBean> findProjectsByOwnerId(long ownerId) throws SQLException {
        return findProjectsByOwnerId(ownerId, null);
    }

    public List<ProjectBean> findProjectsByOwnerId(long ownerId, MyProjectFilter filter) throws SQLException {
        String titleKeyword = filter == null ? null : filter.titleKeyword;
        String type = filter == null ? null : filter.type;
        String status = filter == null ? null : filter.status;
        String visibility = filter == null ? null : filter.visibility;
        String sql = "SELECT p.id, p.title, p.type, p.category, p.description, p.budget, p.currency, p.region, p.target_date, "
                + "p.funding_model, p.visibility, p.tags, p.status, "
                + "GROUP_CONCAT(DISTINCT u.username ORDER BY u.username SEPARATOR ', ') AS owner_usernames "
                + "FROM projects p "
                + "JOIN project_owners po_filter ON po_filter.project_id = p.id "
                + "LEFT JOIN project_owners po ON po.project_id = p.id "
                + "LEFT JOIN users u ON u.id = po.user_id "
                + "WHERE po_filter.user_id = ? ";
        StringBuilder dynamicSql = new StringBuilder(sql);
        List<Object> params = new ArrayList<>();
        params.add(ownerId);
        appendLikeFilter(dynamicSql, params, "p.title", titleKeyword);
        appendLikeFilter(dynamicSql, params, "p.type", type);
        appendExactFilter(dynamicSql, params, "p.status", status);
        appendExactFilter(dynamicSql, params, "p.visibility", visibility);
        dynamicSql.append("GROUP BY p.id, p.title, p.type, p.category, p.description, p.budget, p.currency, p.region, p.target_date, ")
                .append("p.funding_model, p.visibility, p.tags, p.status ")
                .append("ORDER BY p.created_at DESC, p.id DESC");
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(dynamicSql.toString())) {
            bindParameters(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<ProjectBean> projects = new ArrayList<>();
                while (rs.next()) {
                    projects.add(mapProject(rs));
                }
                return projects;
            }
        }
    }

    public ProjectBean findProjectByIdForOwner(long projectId, long ownerId) throws SQLException {
        String sql = "SELECT p.id, p.title, p.type, p.category, p.description, p.budget, p.currency, p.region, p.target_date, "
                + "p.funding_model, p.visibility, p.tags, p.status, p.min_contribution, p.max_contribution, "
                + "p.shared_project, p.team_size, p.contact_preference, p.website_url, p.repository_url, "
                + "GROUP_CONCAT(DISTINCT u.username ORDER BY u.username SEPARATOR ', ') AS owner_usernames "
                + "FROM projects p "
                + "LEFT JOIN project_owners po ON po.project_id = p.id "
                + "LEFT JOIN users u ON u.id = po.user_id "
                + "WHERE p.id = ? "
                + "AND EXISTS (SELECT 1 FROM project_owners po_filter WHERE po_filter.project_id = p.id AND po_filter.user_id = ?) "
                + "GROUP BY p.id, p.title, p.type, p.category, p.description, p.budget, p.currency, p.region, p.target_date, "
                + "p.funding_model, p.visibility, p.tags, p.status, p.min_contribution, p.max_contribution, "
                + "p.shared_project, p.team_size, p.contact_preference, p.website_url, p.repository_url";
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, projectId);
            ps.setLong(2, ownerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return mapProjectDetails(rs);
            }
        }
    }

    public boolean updateProjectByOwner(ProjectBean project, long ownerId) throws SQLException {
        String sql = "UPDATE projects p "
                + "JOIN project_owners po_filter ON po_filter.project_id = p.id "
                + "SET p.title = ?, p.type = ?, p.category = ?, p.description = ?, p.budget = ?, p.currency = ?, "
                + "p.region = ?, p.target_date = ?, p.min_contribution = ?, p.max_contribution = ?, p.funding_model = ?, "
                + "p.visibility = ?, p.contact_preference = ?, p.website_url = ?, p.repository_url = ?, p.tags = ? "
                + "WHERE p.id = ? AND po_filter.user_id = ?";
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, project.getTitle());
            ps.setString(2, project.getType());
            ps.setString(3, project.getCategory());
            ps.setString(4, project.getDescription());
            ps.setBigDecimal(5, project.getEstimatedBudget());
            ps.setString(6, project.getCurrency());
            ps.setString(7, project.getRegion());
            ps.setDate(8, Date.valueOf(project.getTargetDate()));
            ps.setBigDecimal(9, project.getMinContribution());
            ps.setBigDecimal(10, project.getMaxContribution());
            ps.setString(11, project.getFundingModel());
            ps.setString(12, project.getVisibility());
            ps.setString(13, project.getContactPreference());
            ps.setString(14, project.getWebsiteUrl());
            ps.setString(15, project.getRepositoryUrl());
            ps.setString(16, project.getTags());
            ps.setLong(17, project.getId());
            ps.setLong(18, ownerId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteProjectByOwner(long projectId, long ownerId) throws SQLException {
        String sql = "DELETE p FROM projects p "
                + "JOIN project_owners po_filter ON po_filter.project_id = p.id "
                + "WHERE p.id = ? AND po_filter.user_id = ?";
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, projectId);
            ps.setLong(2, ownerId);
            return ps.executeUpdate() > 0;
        }
    }

    public ProjectBean findPublicProjectById(long projectId) throws SQLException {
        String sql = "SELECT p.id, p.title, p.type, p.category, p.description, p.budget, p.currency, p.region, p.target_date, "
                + "p.funding_model, p.visibility, p.tags, p.status, p.min_contribution, p.max_contribution, "
                + "p.shared_project, p.team_size, p.contact_preference, p.website_url, p.repository_url, "
                + "GROUP_CONCAT(DISTINCT u.username ORDER BY u.username SEPARATOR ', ') AS owner_usernames "
                + "FROM projects p "
                + "LEFT JOIN project_owners po ON po.project_id = p.id "
                + "LEFT JOIN users u ON u.id = po.user_id "
                + "WHERE p.id = ? AND p.visibility = 'PUBLIC' "
                + "GROUP BY p.id, p.title, p.type, p.category, p.description, p.budget, p.currency, p.region, p.target_date, "
                + "p.funding_model, p.visibility, p.tags, p.status, p.min_contribution, p.max_contribution, "
                + "p.shared_project, p.team_size, p.contact_preference, p.website_url, p.repository_url";
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return mapProjectDetails(rs);
            }
        }
    }

    public List<ProjectBean> findProjectsVisibleToSponsor(ProjectFilter filter, long sponsorUserId) throws SQLException {
        ProjectFilter safeFilter = filter == null
                ? new ProjectFilter(null, null, null, null, null, null, null, null)
                : filter;
        StringBuilder sql = new StringBuilder(
                "SELECT p.id, p.title, p.type, p.category, p.description, p.budget, p.currency, p.region, p.target_date, "
                        + "p.funding_model, p.visibility, p.tags, p.status, "
                        + "GROUP_CONCAT(DISTINCT u.username ORDER BY u.username SEPARATOR ', ') AS owner_usernames "
                        + "FROM projects p "
                        + "LEFT JOIN project_owners po ON po.project_id = p.id "
                        + "LEFT JOIN users u ON u.id = po.user_id "
                        + "WHERE (p.visibility = 'PUBLIC' OR (p.visibility = 'INVITE_ONLY' AND EXISTS ("
                        + "SELECT 1 FROM sponsorship_requests sr "
                        + "WHERE sr.project_id = p.id "
                        + "AND sr.sponsor_user_id = ? "
                        + "AND sr.request_type = 'OWNER_INVITE' "
                        + "AND sr.status IN ('REQUESTED', 'CONFIRMED')"
                        + ")))"
        );
        List<Object> params = new ArrayList<>();
        params.add(sponsorUserId);

        appendLikeFilter(sql, params, "p.title", safeFilter.titleKeyword);
        appendLikeFilter(sql, params, "p.type", safeFilter.type);
        appendLikeFilter(sql, params, "p.category", safeFilter.category);
        appendLikeFilter(sql, params, "p.region", safeFilter.region);
        appendExactFilter(sql, params, "p.status", safeFilter.status);
        appendOwnerUsernameFilter(sql, params, safeFilter.ownerUsername);
        appendBudgetMinFilter(sql, params, safeFilter.budgetMin);
        appendBudgetMaxFilter(sql, params, safeFilter.budgetMax);

        sql.append(" GROUP BY p.id, p.title, p.type, p.category, p.description, p.budget, p.currency, p.region, p.target_date, ")
                .append("p.funding_model, p.visibility, p.tags, p.status ")
                .append("ORDER BY p.created_at DESC, p.id DESC");

        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            bindParameters(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<ProjectBean> projects = new ArrayList<>();
                while (rs.next()) {
                    projects.add(mapProject(rs));
                }
                return projects;
            }
        }
    }

    public ProjectBean findProjectByIdForSponsor(long projectId, long sponsorUserId) throws SQLException {
        String sql = "SELECT p.id, p.title, p.type, p.category, p.description, p.budget, p.currency, p.region, p.target_date, "
                + "p.funding_model, p.visibility, p.tags, p.status, p.min_contribution, p.max_contribution, "
                + "p.shared_project, p.team_size, p.contact_preference, p.website_url, p.repository_url, "
                + "GROUP_CONCAT(DISTINCT u.username ORDER BY u.username SEPARATOR ', ') AS owner_usernames "
                + "FROM projects p "
                + "LEFT JOIN project_owners po ON po.project_id = p.id "
                + "LEFT JOIN users u ON u.id = po.user_id "
                + "WHERE p.id = ? AND (p.visibility = 'PUBLIC' OR (p.visibility = 'INVITE_ONLY' AND EXISTS ("
                + "SELECT 1 FROM sponsorship_requests sr "
                + "WHERE sr.project_id = p.id "
                + "AND sr.sponsor_user_id = ? "
                + "AND sr.request_type = 'OWNER_INVITE' "
                + "AND sr.status IN ('REQUESTED', 'CONFIRMED')"
                + "))) "
                + "GROUP BY p.id, p.title, p.type, p.category, p.description, p.budget, p.currency, p.region, p.target_date, "
                + "p.funding_model, p.visibility, p.tags, p.status, p.min_contribution, p.max_contribution, "
                + "p.shared_project, p.team_size, p.contact_preference, p.website_url, p.repository_url";
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, projectId);
            ps.setLong(2, sponsorUserId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return mapProjectDetails(rs);
            }
        }
    }

    public boolean isOwnerOfProject(long projectId, long userId) throws SQLException {
        String sql = "SELECT 1 FROM project_owners WHERE project_id = ? AND user_id = ?";
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, projectId);
            ps.setLong(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void appendLikeFilter(StringBuilder sql, List<Object> params, String column, String value) {
        if (value == null || value.trim().isEmpty()) {
            return;
        }
        sql.append(" AND ").append(column).append(" LIKE ?");
        params.add("%" + value.trim() + "%");
    }

    private void appendExactFilter(StringBuilder sql, List<Object> params, String column, String value) {
        if (value == null || value.trim().isEmpty()) {
            return;
        }
        sql.append(" AND ").append(column).append(" = ?");
        params.add(value.trim());
    }

    private void appendOwnerUsernameFilter(StringBuilder sql, List<Object> params, String ownerUsername) {
        if (ownerUsername == null || ownerUsername.trim().isEmpty()) {
            return;
        }
        sql.append(" AND EXISTS (")
                .append("SELECT 1 FROM project_owners po2 ")
                .append("JOIN users u2 ON u2.id = po2.user_id ")
                .append("WHERE po2.project_id = p.id AND u2.username LIKE ?")
                .append(")");
        params.add("%" + ownerUsername.trim() + "%");
    }

    private void appendBudgetMinFilter(StringBuilder sql, List<Object> params, BigDecimal budgetMin) {
        if (budgetMin == null) {
            return;
        }
        sql.append(" AND p.budget >= ?");
        params.add(budgetMin);
    }

    private void appendBudgetMaxFilter(StringBuilder sql, List<Object> params, BigDecimal budgetMax) {
        if (budgetMax == null) {
            return;
        }
        sql.append(" AND p.budget <= ?");
        params.add(budgetMax);
    }

    private void bindParameters(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            Object value = params.get(i);
            int index = i + 1;
            if (value instanceof BigDecimal) {
                ps.setBigDecimal(index, (BigDecimal) value);
            } else {
                ps.setObject(index, value);
            }
        }
    }

    private ProjectBean mapProject(ResultSet rs) throws SQLException {
        ProjectBean project = new ProjectBean();
        project.setId(rs.getLong("id"));
        project.setTitle(rs.getString("title"));
        project.setType(rs.getString("type"));
        project.setCategory(rs.getString("category"));
        project.setDescription(rs.getString("description"));
        project.setEstimatedBudget(rs.getBigDecimal("budget"));
        project.setCurrency(rs.getString("currency"));
        project.setRegion(rs.getString("region"));
        Date targetDate = rs.getDate("target_date");
        project.setTargetDate(targetDate == null ? null : targetDate.toLocalDate());
        project.setFundingModel(rs.getString("funding_model"));
        project.setVisibility(rs.getString("visibility"));
        project.setTags(rs.getString("tags"));
        project.setStatus(rs.getString("status"));
        project.setOwnerUsernames(rs.getString("owner_usernames"));
        return project;
    }

    private ProjectBean mapProjectDetails(ResultSet rs) throws SQLException {
        ProjectBean project = mapProject(rs);
        project.setMinContribution(rs.getBigDecimal("min_contribution"));
        project.setMaxContribution(rs.getBigDecimal("max_contribution"));
        project.setSharedProject(rs.getBoolean("shared_project"));
        int teamSize = rs.getInt("team_size");
        project.setTeamSize(rs.wasNull() ? null : teamSize);
        project.setContactPreference(rs.getString("contact_preference"));
        project.setWebsiteUrl(rs.getString("website_url"));
        project.setRepositoryUrl(rs.getString("repository_url"));
        return project;
    }

    public static final class ProjectFilter {
        private final String titleKeyword;
        private final String type;
        private final String category;
        private final String region;
        private final String status;
        private final String ownerUsername;
        private final BigDecimal budgetMin;
        private final BigDecimal budgetMax;

        public ProjectFilter(String titleKeyword, String type, String category, String region, String status,
                             String ownerUsername, BigDecimal budgetMin, BigDecimal budgetMax) {
            this.titleKeyword = titleKeyword;
            this.type = type;
            this.category = category;
            this.region = region;
            this.status = status;
            this.ownerUsername = ownerUsername;
            this.budgetMin = budgetMin;
            this.budgetMax = budgetMax;
        }
    }

    public static final class MyProjectFilter {
        private final String titleKeyword;
        private final String type;
        private final String status;
        private final String visibility;

        public MyProjectFilter(String titleKeyword, String type, String status) {
            this(titleKeyword, type, status, null);
        }

        public MyProjectFilter(String titleKeyword, String type, String status, String visibility) {
            this.titleKeyword = titleKeyword;
            this.type = type;
            this.status = status;
            this.visibility = visibility;
        }
    }
}
