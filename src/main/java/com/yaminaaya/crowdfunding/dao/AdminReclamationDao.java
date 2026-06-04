package com.yaminaaya.crowdfunding.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.yaminaaya.crowdfunding.model.ReclamationBean;
import com.yaminaaya.crowdfunding.util.DbConnectionProvider;

public class AdminReclamationDao {

    public List<ReclamationBean> findAll() throws SQLException {
        String sql = "SELECT r.id, r.owner_user_id, r.category, r.target_type, r.target_user_id, r.target_project_id, "
                + "r.title, r.description, r.status, r.admin_reply, r.replied_at, r.created_at, r.updated_at, "
                + "owner.username AS owner_username, tu.username AS target_username, tp.title AS target_project_title "
                + "FROM reclamations r "
                + "JOIN users owner ON owner.id = r.owner_user_id "
                + "LEFT JOIN users tu ON tu.id = r.target_user_id "
                + "LEFT JOIN projects tp ON tp.id = r.target_project_id "
                + "ORDER BY r.created_at DESC, r.id DESC";
        List<ReclamationBean> items = new ArrayList<>();
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                items.add(mapRow(rs));
            }
        }
        return items;
    }

    public ReclamationBean findById(long reclamationId) throws SQLException {
        String sql = "SELECT r.id, r.owner_user_id, r.category, r.target_type, r.target_user_id, r.target_project_id, "
                + "r.title, r.description, r.status, r.admin_reply, r.replied_at, r.created_at, r.updated_at, "
                + "owner.username AS owner_username, tu.username AS target_username, tp.title AS target_project_title "
                + "FROM reclamations r "
                + "JOIN users owner ON owner.id = r.owner_user_id "
                + "LEFT JOIN users tu ON tu.id = r.target_user_id "
                + "LEFT JOIN projects tp ON tp.id = r.target_project_id "
                + "WHERE r.id = ?";
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, reclamationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return mapRow(rs);
            }
        }
    }

    public boolean reply(long reclamationId, String adminReply, String status) throws SQLException {
        String sql = "UPDATE reclamations SET admin_reply = ?, status = ?, replied_at = CURRENT_TIMESTAMP, "
                + "updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, adminReply);
            ps.setString(2, status);
            ps.setLong(3, reclamationId);
            return ps.executeUpdate() == 1;
        }
    }

    private ReclamationBean mapRow(ResultSet rs) throws SQLException {
        ReclamationBean bean = new ReclamationBean();
        bean.setId(rs.getLong("id"));
        bean.setOwnerUserId(rs.getLong("owner_user_id"));
        bean.setCategory(rs.getString("category"));
        bean.setTargetType(rs.getString("target_type"));
        long targetUserId = rs.getLong("target_user_id");
        bean.setTargetUserId(rs.wasNull() ? null : targetUserId);
        long targetProjectId = rs.getLong("target_project_id");
        bean.setTargetProjectId(rs.wasNull() ? null : targetProjectId);
        bean.setTitle(rs.getString("title"));
        bean.setDescription(rs.getString("description"));
        bean.setStatus(rs.getString("status"));
        bean.setAdminReply(rs.getString("admin_reply"));
        bean.setOwnerUsername(rs.getString("owner_username"));
        bean.setTargetUsername(rs.getString("target_username"));
        bean.setTargetProjectTitle(rs.getString("target_project_title"));

        Timestamp repliedAt = rs.getTimestamp("replied_at");
        if (repliedAt != null) {
            bean.setRepliedAt(repliedAt.toLocalDateTime());
        }
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            bean.setCreatedAt(createdAt.toLocalDateTime());
        }
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            bean.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        return bean;
    }
}
