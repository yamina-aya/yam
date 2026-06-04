package com.yaminaaya.crowdfunding.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.yaminaaya.crowdfunding.model.UserProfileBean;
import com.yaminaaya.crowdfunding.util.DbConnectionProvider;

public class AuthDao {

    public UserProfileBean findByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, first_name, last_name, password_hash, role, status FROM users WHERE username = ?";
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                UserProfileBean user = new UserProfileBean();
                user.setId(rs.getLong("id"));
                user.setUsername(rs.getString("username"));
                user.setFirstName(rs.getString("first_name"));
                user.setLastName(rs.getString("last_name"));
                user.setPasswordHash(rs.getString("password_hash"));
                user.setRole(rs.getString("role"));
                user.setStatus(rs.getString("status"));
                return user;
            }
        }
    }

    public boolean usernameExists(String username) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE username = ?";
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE email = ?";
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public long createUser(String firstName, String lastName, String username, String email, String role, String passwordHash) throws SQLException {
        if (username.length() > 50) {
            throw new SQLException("Username exceeds maximum length.");
        }

        String sql = "INSERT INTO users (username, first_name, last_name, email, password_hash, role, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, 'ACTIVE')";
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, username);
            ps.setString(2, firstName);
            ps.setString(3, lastName);
            ps.setString(4, email);
            ps.setString(5, passwordHash);
            ps.setString(6, role);
            int updated = ps.executeUpdate();
            if (updated != 1) {
                throw new SQLException("User registration failed for username " + username);
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            throw new SQLException("User registration did not return generated key");
        }
    }
}
