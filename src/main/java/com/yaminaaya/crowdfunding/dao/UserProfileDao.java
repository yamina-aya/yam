package com.yaminaaya.crowdfunding.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.yaminaaya.crowdfunding.model.UserProfileBean;
import com.yaminaaya.crowdfunding.util.DbConnectionProvider;

import jakarta.servlet.http.HttpSession;

public class UserProfileDao {
    private static final int MAX_SPONSOR_SEARCH_LIMIT = 200;

    public UserProfileBean findById(long userId) throws SQLException {
    	String sql = "SELECT id, username, first_name, last_name, email, phone_number, password_hash, "
    	        + "address, bio, photo_path, role, status, preferred_currency "
    	        + "FROM users WHERE id = ?";

        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                UserProfileBean user = new UserProfileBean();
                user.setId(rs.getLong("id"));
                user.setUsername(rs.getString("username"));
                user.setFirstName(rs.getString("first_name"));
                user.setLastName(rs.getString("last_name"));
                String email = rs.getString("email");
                user.setEmail(email == null ? null : email.trim().toLowerCase());
                user.setPhoneNumber(rs.getString("phone_number"));
                user.setPasswordHash(rs.getString("password_hash"));
                user.setAddress(rs.getString("address"));
                user.setBio(rs.getString("bio"));
                String photoPath = rs.getString("photo_path");
                user.setPhotoPath(photoPath == null ? null : photoPath.trim());
                user.setRole(rs.getString("role"));
                user.setPreferredCurrency(rs.getString("preferred_currency"));;
                return user;
            }
        }
    }

    public void updateProfile(UserProfileBean user) throws SQLException {
    	String sql = "UPDATE users SET username = ?, email = ?, phone_number = ?, "
    	        + "address = ?, bio = ?, photo_path = ?, preferred_currency = ?, "
    	        + "updated_at = CURRENT_TIMESTAMP WHERE id = ?";

        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhoneNumber());
            ps.setString(4, user.getAddress());
            ps.setString(5, user.getBio());
            ps.setString(6, user.getPhotoPath());
            ps.setString(7, user.getPreferredCurrency() != null ? user.getPreferredCurrency() : "AUTO");
            ps.setLong(8, user.getId()); // ← index décalé de 7 à 8
            if (ps.executeUpdate() != 1) {
                throw new SQLException("Profile update failed for user id " + user.getId());
            }
            
                   }
    }
    
    
   
    
    
    
    

    public void updatePasswordHash(long userId, String passwordHash) throws SQLException {
        String sql = "UPDATE users SET password_hash = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";

        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, passwordHash);
            ps.setLong(2, userId);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("Password update failed for user id " + userId);
            }
        }
    }

    public boolean usernameExistsForAnotherUser(String username, long currentUserId) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE username = ? AND id <> ?";
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setLong(2, currentUserId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean emailExistsForAnotherUser(String email, long currentUserId) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE email = ? AND id <> ?";
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setLong(2, currentUserId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<UserProfileBean> findSponsors(String query, int limit) throws SQLException {
        int safeLimit = Math.max(1, Math.min(limit, MAX_SPONSOR_SEARCH_LIMIT));
        StringBuilder sql = new StringBuilder(
                "SELECT id, username, first_name, last_name, email, role, status "
                        + "FROM users WHERE role = 'SPONSOR'"
        );
        List<Object> params = new ArrayList<>();
        if (query != null && !query.trim().isEmpty()) {
            sql.append(" AND (username LIKE ? OR first_name LIKE ? OR last_name LIKE ?)");
            String likeValue = "%" + query.trim() + "%";
            params.add(likeValue);
            params.add(likeValue);
            params.add(likeValue);
        }
        sql.append(" ORDER BY username ASC LIMIT ?");
        params.add(safeLimit);

        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<UserProfileBean> sponsors = new ArrayList<>();
                while (rs.next()) {
                    UserProfileBean user = new UserProfileBean();
                    user.setId(rs.getLong("id"));
                    user.setUsername(rs.getString("username"));
                    user.setFirstName(rs.getString("first_name"));
                    user.setLastName(rs.getString("last_name"));
                    user.setEmail(rs.getString("email"));
                    user.setRole(rs.getString("role"));
                    user.setStatus(rs.getString("status"));
                    sponsors.add(user);
                }
                return sponsors;
            }
        }
    }
}
