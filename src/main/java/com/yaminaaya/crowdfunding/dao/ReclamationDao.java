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

public class ReclamationDao {

    public long create(ReclamationBean reclamation) throws SQLException {
        String sql = "INSERT INTO reclamations (owner_user_id, category, target_type, target_user_id, target_project_id, "
                + "title, description, status) VALUES (?, ?, ?, ?, ?, ?, ?, 'OPEN')";
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, reclamation.getOwnerUserId());
            ps.setString(2, reclamation.getCategory());
            ps.setString(3, reclamation.getTargetType());
            if (reclamation.getTargetUserId() == null) {
                ps.setNull(4, java.sql.Types.BIGINT);
            } else {
                ps.setLong(4, reclamation.getTargetUserId());
            }
            if (reclamation.getTargetProjectId() == null) {
                ps.setNull(5, java.sql.Types.BIGINT);
            } else {
                ps.setLong(5, reclamation.getTargetProjectId());
            }
            ps.setString(6, reclamation.getTitle());
            ps.setString(7, reclamation.getDescription());

            int updated = ps.executeUpdate();
            if (updated != 1) {
                throw new SQLException("Reclamation creation failed.");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Reclamation creation did not return generated key.");
                }
                return keys.getLong(1);
            }
        }
    }

    public List<ReclamationBean> findByOwnerUserId(long ownerUserId) throws SQLException {
        String sql = "SELECT id, owner_user_id, category, target_type, target_user_id, target_project_id, title, "
                + "description, status, admin_reply, replied_at, created_at, updated_at "
                + "FROM reclamations WHERE owner_user_id = ? ORDER BY created_at DESC";
        List<ReclamationBean> reclamations = new ArrayList<>();
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, ownerUserId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    reclamations.add(mapRow(rs));
                }
            }
        }
        return reclamations;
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
