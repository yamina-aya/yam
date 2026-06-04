package com.yaminaaya.crowdfunding.dao;

import java.sql.*;
import java.util.*;

import com.yaminaaya.crowdfunding.util.DbConnectionProvider;

public class AdminEmailDao {

    public List<String> findAllAdminEmails() throws SQLException {
        String sql = "SELECT email FROM users WHERE role = 'ADMIN' AND status = 'ACTIVE'";
        List<String> emails = new ArrayList<>();
        try (Connection conn = DbConnectionProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                emails.add(rs.getString("email"));
            }
        }
        return emails;
    }
}