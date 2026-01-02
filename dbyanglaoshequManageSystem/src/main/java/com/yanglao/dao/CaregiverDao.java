package com.yanglao.dao;

import com.yanglao.db.DBUtil;
import com.yanglao.entity.Caregiver;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CaregiverDao {

    public Caregiver findByUsername(String username) {
        String sql = "SELECT * FROM t_caregiver WHERE username=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Caregiver findById(long id) {
        String sql = "SELECT * FROM t_caregiver WHERE id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public long insert(Caregiver c) {
        String sql = "INSERT INTO t_caregiver(username, password_hash, name, gender, phone, id_card, status) VALUES(?,?,?,?,?,?,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getUsername());
            ps.setString(2, c.getPasswordHash());
            ps.setString(3, c.getName());
            ps.setString(4, c.getGender());
            ps.setString(5, c.getPhone());
            ps.setString(6, c.getIdCard());
            ps.setString(7, c.getStatus() == null ? "启用" : c.getStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void updateProfile(Caregiver c) {
        String sql = "UPDATE t_caregiver SET name=?, gender=?, phone=?, id_card=? WHERE id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getGender());
            ps.setString(3, c.getPhone());
            ps.setString(4, c.getIdCard());
            ps.setLong(5, c.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void updateStatus(long id, String status) {
        String sql = "UPDATE t_caregiver SET status=? WHERE id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Caregiver> listAll() {
        String sql = "SELECT * FROM t_caregiver ORDER BY id DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Caregiver> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Caregiver map(ResultSet rs) throws SQLException {
        Caregiver c = new Caregiver();
        c.setId(rs.getLong("id"));
        c.setUsername(rs.getString("username"));
        c.setPasswordHash(rs.getString("password_hash"));
        c.setName(rs.getString("name"));
        c.setGender(rs.getString("gender"));
        c.setPhone(rs.getString("phone"));
        c.setIdCard(rs.getString("id_card"));
        c.setStatus(rs.getString("status"));
        c.setCreatedAt(rs.getTimestamp("created_at"));
        c.setUpdatedAt(rs.getTimestamp("updated_at"));
        return c;
    }
}

