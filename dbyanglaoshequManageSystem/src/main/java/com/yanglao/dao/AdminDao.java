package com.yanglao.dao;

import com.yanglao.db.DBUtil;
import com.yanglao.entity.Admin;

import java.sql.*;

public class AdminDao {

    public Admin findByUsername(String username) {
        String sql = "SELECT id, username, password_hash, real_name, phone, created_at FROM t_admin WHERE username=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Admin a = new Admin();
                    a.setId(rs.getLong("id"));
                    a.setUsername(rs.getString("username"));
                    a.setPasswordHash(rs.getString("password_hash"));
                    a.setRealName(rs.getString("real_name"));
                    a.setPhone(rs.getString("phone"));
                    a.setCreatedAt(rs.getTimestamp("created_at"));
                    return a;
                }
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}

