package com.yaminaaya.crowdfunding.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.yaminaaya.crowdfunding.model.ProjectBean;
import com.yaminaaya.crowdfunding.util.DbConnectionProvider;

public class AdminProjectDao {

    public List<ProjectBean> findAllProjects() throws SQLException {
        String sql = "SELECT p.id, p.title, p.type, p.category, p.description, p.budget, p.currency, p.region, p.target_date, "
                + "p.funding_model, p.visibility, p.tags, p.status, "
                + "GROUP_CONCAT(DISTINCT u.username ORDER BY u.username SEPARATOR ', ') AS owner_usernames "
                + "FROM projects p "
                + "LEFT JOIN project_owners po ON po.project_id = p.id "
                + "LEFT JOIN users u ON u.id = po.user_id "
                + "GROUP BY p.id, p.title, p.type, p.category, p.description, p.budget, p.currency, p.region, p.target_date, "
                + "p.funding_model, p.visibility, p.tags, p.status "
                + "ORDER BY p.created_at DESC, p.id DESC";
        List<ProjectBean> projects = new ArrayList<>();
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                projects.add(mapProject(rs));
            }
        }
        return projects;
    }

    public ProjectBean findById(long projectId) throws SQLException {
        String sql = "SELECT p.id, p.title, p.type, p.category, p.description, p.budget, p.currency, p.region, p.target_date, "
                + "p.min_contribution, p.max_contribution, p.funding_model, p.visibility, p.shared_project, p.team_size, "
                + "p.contact_preference, p.website_url, p.repository_url, p.tags, p.status, "
                + "GROUP_CONCAT(DISTINCT u.username ORDER BY u.username SEPARATOR ', ') AS owner_usernames "
                + "FROM projects p "
                + "LEFT JOIN project_owners po ON po.project_id = p.id "
                + "LEFT JOIN users u ON u.id = po.user_id "
                + "WHERE p.id = ? "
                + "GROUP BY p.id, p.title, p.type, p.category, p.description, p.budget, p.currency, p.region, p.target_date, "
                + "p.min_contribution, p.max_contribution, p.funding_model, p.visibility, p.shared_project, p.team_size, "
                + "p.contact_preference, p.website_url, p.repository_url, p.tags, p.status";
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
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
}
