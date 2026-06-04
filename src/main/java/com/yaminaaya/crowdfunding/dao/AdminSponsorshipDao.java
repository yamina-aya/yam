package com.yaminaaya.crowdfunding.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.yaminaaya.crowdfunding.model.SponsorshipRequestBean;
import com.yaminaaya.crowdfunding.util.DbConnectionProvider;

public class AdminSponsorshipDao {

    public List<SponsorshipRequestBean> findAll() throws SQLException {
        String sql = "SELECT sr.id, sr.project_id, sr.sponsor_user_id, sr.offered_amount, sr.message, sr.status, sr.created_at, sr.updated_at, "
                + "p.title AS project_title, p.status AS project_status, p.target_date, p.type AS project_type, p.category AS project_category, "
                + "p.currency AS project_currency, "
                + "s.username AS sponsor_username, "
                + "GROUP_CONCAT(DISTINCT u.username ORDER BY u.username SEPARATOR ', ') AS owner_usernames "
                + "FROM sponsorship_requests sr "
                + "JOIN projects p ON p.id = sr.project_id "
                + "JOIN users s ON s.id = sr.sponsor_user_id "
                + "LEFT JOIN project_owners po ON po.project_id = p.id "
                + "LEFT JOIN users u ON u.id = po.user_id "
                + "GROUP BY sr.id, sr.project_id, sr.sponsor_user_id, sr.offered_amount, sr.message, sr.status, sr.created_at, sr.updated_at, "
                + "p.title, p.status, p.target_date, p.type, p.category, p.currency, s.username "
                + "ORDER BY sr.created_at DESC, sr.id DESC";
        List<SponsorshipRequestBean> items = new ArrayList<>();
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                items.add(mapItem(rs));
            }
        }
        return items;
    }

    public boolean cancelByAdmin(long requestId) throws SQLException {
        String sql = "UPDATE sponsorship_requests SET status = 'CANCELLED', updated_at = CURRENT_TIMESTAMP "
                + "WHERE id = ? AND status <> 'CANCELLED'";
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, requestId);
            return ps.executeUpdate() == 1;
        }
    }

    public SponsorshipRequestBean findById(long requestId) throws SQLException {
        String sql = "SELECT sr.id, sr.project_id, sr.sponsor_user_id, sr.offered_amount, sr.message, sr.status, sr.created_at, sr.updated_at, "
                + "p.title AS project_title, p.status AS project_status, p.target_date, p.type AS project_type, p.category AS project_category, "
                + "p.currency AS project_currency, "
                + "s.username AS sponsor_username, "
                + "GROUP_CONCAT(DISTINCT u.username ORDER BY u.username SEPARATOR ', ') AS owner_usernames "
                + "FROM sponsorship_requests sr "
                + "JOIN projects p ON p.id = sr.project_id "
                + "JOIN users s ON s.id = sr.sponsor_user_id "
                + "LEFT JOIN project_owners po ON po.project_id = p.id "
                + "LEFT JOIN users u ON u.id = po.user_id "
                + "WHERE sr.id = ? "
                + "GROUP BY sr.id, sr.project_id, sr.sponsor_user_id, sr.offered_amount, sr.message, sr.status, sr.created_at, sr.updated_at, "
                + "p.title, p.status, p.target_date, p.type, p.category, p.currency, s.username";
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return mapItem(rs);
            }
        }
    }

    private SponsorshipRequestBean mapItem(ResultSet rs) throws SQLException {
        SponsorshipRequestBean item = new SponsorshipRequestBean();
        item.setId(rs.getLong("id"));
        item.setProjectId(rs.getLong("project_id"));
        item.setSponsorUserId(rs.getLong("sponsor_user_id"));
        item.setOfferedAmount(rs.getBigDecimal("offered_amount"));
        item.setMessage(rs.getString("message"));
        item.setStatus(rs.getString("status"));
        item.setProjectTitle(rs.getString("project_title"));
        item.setProjectStatus(rs.getString("project_status"));
        item.setProjectType(rs.getString("project_type"));
        item.setProjectCategory(rs.getString("project_category"));
        item.setProjectCurrency(rs.getString("project_currency"));
        item.setSponsorUsername(rs.getString("sponsor_username"));
        item.setOwnerUsernames(rs.getString("owner_usernames"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        item.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        item.setUpdatedAt(updatedAt == null ? null : updatedAt.toLocalDateTime());
        Date targetDate = rs.getDate("target_date");
        item.setTargetDate(targetDate == null ? null : targetDate.toLocalDate());
        return item;
    }
}
