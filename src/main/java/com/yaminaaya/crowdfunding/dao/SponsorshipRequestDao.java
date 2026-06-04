package com.yaminaaya.crowdfunding.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.yaminaaya.crowdfunding.model.SponsorshipRequestBean;
import com.yaminaaya.crowdfunding.util.DbConnectionProvider;

public class SponsorshipRequestDao {
    private static final String REQUEST_TYPE_SPONSOR_REQUEST = "SPONSOR_REQUEST";
    private static final String REQUEST_TYPE_OWNER_INVITE = "OWNER_INVITE";

    public boolean existsByProjectAndSponsor(long projectId, long sponsorUserId) throws SQLException {
        String sql = "SELECT 1 FROM sponsorship_requests WHERE project_id = ? AND sponsor_user_id = ?";
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, projectId);
            ps.setLong(2, sponsorUserId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void createRequest(long projectId, long sponsorUserId, BigDecimal offeredAmount, String message) throws SQLException {
        String sql = "INSERT INTO sponsorship_requests (project_id, sponsor_user_id, offered_amount, message, request_type, status) "
                + "VALUES (?, ?, ?, ?, ?, 'REQUESTED')";
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, projectId);
            ps.setLong(2, sponsorUserId);
            if (offeredAmount == null) {
                ps.setNull(3, java.sql.Types.DECIMAL);
            } else {
                ps.setBigDecimal(3, offeredAmount);
            }
            ps.setString(4, message);
            ps.setString(5, REQUEST_TYPE_SPONSOR_REQUEST);
            ps.executeUpdate();
        }
    }

    public void createOwnerInvite(long projectId, long sponsorUserId, String message) throws SQLException {
        String sql = "INSERT INTO sponsorship_requests (project_id, sponsor_user_id, offered_amount, message, request_type, status) "
                + "VALUES (?, ?, NULL, ?, ?, 'REQUESTED')";
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, projectId);
            ps.setLong(2, sponsorUserId);
            ps.setString(3, message);
            ps.setString(4, REQUEST_TYPE_OWNER_INVITE);
            ps.executeUpdate();
        }
    }

    public SponsorshipRequestBean findByProjectAndSponsor(long projectId, long sponsorUserId) throws SQLException {
        String sql = "SELECT sr.id, sr.project_id, sr.sponsor_user_id, sr.offered_amount, sr.message, sr.request_type, sr.status, "
                + "sr.created_at, sr.updated_at, p.title AS project_title, p.status AS project_status, p.target_date, "
                + "p.type AS project_type, p.category AS project_category, p.currency AS project_currency, "
                + "GROUP_CONCAT(DISTINCT u.username ORDER BY u.username SEPARATOR ', ') AS owner_usernames "
                + "FROM sponsorship_requests sr "
                + "JOIN projects p ON p.id = sr.project_id "
                + "LEFT JOIN project_owners po ON po.project_id = p.id "
                + "LEFT JOIN users u ON u.id = po.user_id "
                + "WHERE sr.project_id = ? AND sr.sponsor_user_id = ? "
                + "GROUP BY sr.id, sr.project_id, sr.sponsor_user_id, sr.offered_amount, sr.message, sr.request_type, sr.status, "
                + "sr.created_at, sr.updated_at, p.title, p.status, p.target_date, p.type, p.category, p.currency";
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, projectId);
            ps.setLong(2, sponsorUserId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return mapItem(rs);
            }
        }
    }

    public List<SponsorshipRequestBean> findBySponsor(long sponsorUserId, String sponsorshipState) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT sr.id, sr.project_id, sr.sponsor_user_id, sr.offered_amount, sr.message, sr.request_type, sr.status, sr.created_at, sr.updated_at, "
                        + "p.title AS project_title, p.status AS project_status, p.target_date, p.type AS project_type, p.category AS project_category, "
                        + "p.currency AS project_currency, "
                        + "GROUP_CONCAT(DISTINCT u.username ORDER BY u.username SEPARATOR ', ') AS owner_usernames "
                        + "FROM sponsorship_requests sr "
                        + "JOIN projects p ON p.id = sr.project_id "
                        + "LEFT JOIN project_owners po ON po.project_id = p.id "
                        + "LEFT JOIN users u ON u.id = po.user_id "
                        + "WHERE sr.sponsor_user_id = ? "
        );
        List<Object> params = new ArrayList<>();
        params.add(sponsorUserId);

        if ("REQUESTED".equals(sponsorshipState)) {
            sql.append("AND sr.status = 'REQUESTED' ");
        } else if ("CONFIRMED".equals(sponsorshipState)) {
            sql.append("AND sr.status = 'CONFIRMED' ");
        } else if ("DECLINED".equals(sponsorshipState)) {
            sql.append("AND sr.status = 'DECLINED' ");
        } else if ("CANCELLED".equals(sponsorshipState) || "CANCELED".equals(sponsorshipState)) {
            sql.append("AND sr.status = 'CANCELLED' ");
        } else if ("IN_PROGRESS".equals(sponsorshipState)) {
            sql.append("AND sr.status = 'CONFIRMED' AND p.status IN ('DRAFT', 'ACTIVE') ");
        } else if ("FINISHED".equals(sponsorshipState)) {
            sql.append("AND sr.status = 'CONFIRMED' AND p.status IN ('CLOSED', 'ARCHIVED') ");
        }

        sql.append("GROUP BY sr.id, sr.project_id, sr.sponsor_user_id, sr.offered_amount, sr.message, sr.request_type, sr.status, sr.created_at, sr.updated_at, ")
                .append("p.title, p.status, p.target_date, p.type, p.category, p.currency ")
                .append("ORDER BY sr.created_at DESC, sr.id DESC");

        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<SponsorshipRequestBean> items = new ArrayList<>();
                while (rs.next()) {
                    items.add(mapItem(rs));
                }
                return items;
            }
        }
    }

    public List<SponsorshipRequestBean> findByOwner(long ownerUserId, String requestState) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT sr.id, sr.project_id, sr.sponsor_user_id, sr.offered_amount, sr.message, sr.request_type, sr.status, sr.created_at, sr.updated_at, "
                        + "p.title AS project_title, p.status AS project_status, p.target_date, p.type AS project_type, p.category AS project_category, "
                        + "p.currency AS project_currency, "
                        + "s.username AS sponsor_username, "
                        + "GROUP_CONCAT(DISTINCT u.username ORDER BY u.username SEPARATOR ', ') AS owner_usernames "
                        + "FROM sponsorship_requests sr "
                        + "JOIN projects p ON p.id = sr.project_id "
                        + "JOIN users s ON s.id = sr.sponsor_user_id "
                        + "JOIN project_owners po_filter ON po_filter.project_id = p.id "
                        + "LEFT JOIN project_owners po ON po.project_id = p.id "
                        + "LEFT JOIN users u ON u.id = po.user_id "
                        + "WHERE po_filter.user_id = ? "
        );
        List<Object> params = new ArrayList<>();
        params.add(ownerUserId);

        String normalizedState = requestState;
        if ("CANCELED".equals(requestState)) {
            normalizedState = "CANCELLED";
        }

        if ("REQUESTED".equals(normalizedState) || "CONFIRMED".equals(normalizedState)
                || "DECLINED".equals(normalizedState) || "CANCELLED".equals(normalizedState)) {
            sql.append("AND sr.status = ? ");
            params.add(normalizedState);
        }

        sql.append("GROUP BY sr.id, sr.project_id, sr.sponsor_user_id, sr.offered_amount, sr.message, sr.request_type, sr.status, sr.created_at, sr.updated_at, ")
                .append("p.title, p.status, p.target_date, p.type, p.category, p.currency, s.username ")
                .append("ORDER BY sr.created_at DESC, sr.id DESC");

        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<SponsorshipRequestBean> items = new ArrayList<>();
                while (rs.next()) {
                    SponsorshipRequestBean item = mapItem(rs);
                    item.setSponsorUsername(rs.getString("sponsor_username"));
                    items.add(item);
                }
                return items;
            }
        }
    }

    public boolean updateRequestStatusByOwner(long requestId, long ownerUserId, String newStatus) throws SQLException {
        String sql = "UPDATE sponsorship_requests sr "
                + "JOIN project_owners po ON po.project_id = sr.project_id "
                + "SET sr.status = ? "
                + "WHERE sr.id = ? AND po.user_id = ? AND sr.status = 'REQUESTED' AND sr.request_type = ?";
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setLong(2, requestId);
            ps.setLong(3, ownerUserId);
            ps.setString(4, REQUEST_TYPE_SPONSOR_REQUEST);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateInviteStatusBySponsor(long requestId, long sponsorUserId, String newStatus) throws SQLException {
        String sql = "UPDATE sponsorship_requests "
                + "SET status = ? "
                + "WHERE id = ? AND sponsor_user_id = ? AND status = 'REQUESTED' AND request_type = ?";
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setLong(2, requestId);
            ps.setLong(3, sponsorUserId);
            ps.setString(4, REQUEST_TYPE_OWNER_INVITE);
            return ps.executeUpdate() > 0;
        }
    }

    private SponsorshipRequestBean mapItem(ResultSet rs) throws SQLException {
        SponsorshipRequestBean item = new SponsorshipRequestBean();
        item.setId(rs.getLong("id"));
        item.setProjectId(rs.getLong("project_id"));
        item.setSponsorUserId(rs.getLong("sponsor_user_id"));
        item.setOfferedAmount(rs.getBigDecimal("offered_amount"));
        item.setMessage(rs.getString("message"));
        item.setRequestType(rs.getString("request_type"));
        item.setStatus(rs.getString("status"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        item.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        item.setUpdatedAt(updatedAt == null ? null : updatedAt.toLocalDateTime());

        item.setProjectTitle(rs.getString("project_title"));
        item.setOwnerUsernames(rs.getString("owner_usernames"));
        item.setProjectStatus(rs.getString("project_status"));
        item.setProjectType(rs.getString("project_type"));
        item.setProjectCategory(rs.getString("project_category"));
        item.setProjectCurrency(rs.getString("project_currency"));

        Date targetDate = rs.getDate("target_date");
        item.setTargetDate(targetDate == null ? null : targetDate.toLocalDate());
        return item;
    }
}
