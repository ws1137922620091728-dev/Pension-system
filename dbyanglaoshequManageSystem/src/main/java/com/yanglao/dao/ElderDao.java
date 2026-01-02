package com.yanglao.dao;

import com.yanglao.db.DBUtil;
import com.yanglao.entity.Elder;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ElderDao {

    public long insert(Elder e) {
        String sql = "INSERT INTO t_elder(name, gender, birthday, id_card, phone, emergency_contact, emergency_phone, check_in_date, status, caregiver_id, bed_id, note) " +
                "VALUES(?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setCommon(ps, e);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
            return 0;
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    public void update(Elder e) {
        String sql = "UPDATE t_elder SET name=?, gender=?, birthday=?, id_card=?, phone=?, emergency_contact=?, emergency_phone=?, check_in_date=?, status=?, caregiver_id=?, bed_id=?, note=? WHERE id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setCommon(ps, e);
            ps.setLong(13, e.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    private void setCommon(PreparedStatement ps, Elder e) throws SQLException {
        ps.setString(1, e.getName());
        ps.setString(2, e.getGender());
        if (e.getBirthday() != null) ps.setDate(3, new java.sql.Date(e.getBirthday().getTime())); else ps.setNull(3, Types.DATE);
        ps.setString(4, e.getIdCard());
        ps.setString(5, e.getPhone());
        ps.setString(6, e.getEmergencyContact());
        ps.setString(7, e.getEmergencyPhone());
        if (e.getCheckInDate() != null) ps.setDate(8, new java.sql.Date(e.getCheckInDate().getTime())); else ps.setNull(8, Types.DATE);
        ps.setString(9, e.getStatus() == null ? "在住" : e.getStatus());
        if (e.getCaregiverId() != null) ps.setLong(10, e.getCaregiverId()); else ps.setNull(10, Types.BIGINT);
        if (e.getBedId() != null) ps.setLong(11, e.getBedId()); else ps.setNull(11, Types.BIGINT);
        ps.setString(12, e.getNote());
    }

    public Elder findById(long id) {
        String sql = "SELECT * FROM t_elder WHERE id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
            return null;
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    public List<Elder> listAll() {
        String sql = "SELECT * FROM t_elder ORDER BY id DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Elder> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    public List<Elder> listByCaregiver(long caregiverId) {
        String sql = "SELECT * FROM t_elder WHERE caregiver_id=? ORDER BY id DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, caregiverId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Elder> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    public void delete(long id) {
        String sql = "DELETE FROM t_elder WHERE id=?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
    }

    private Elder map(ResultSet rs) throws SQLException {
        Elder e = new Elder();
        e.setId(rs.getLong("id"));
        e.setName(rs.getString("name"));
        e.setGender(rs.getString("gender"));
        e.setBirthday(rs.getDate("birthday"));
        e.setIdCard(rs.getString("id_card"));
        e.setPhone(rs.getString("phone"));
        e.setEmergencyContact(rs.getString("emergency_contact"));
        e.setEmergencyPhone(rs.getString("emergency_phone"));
        e.setCheckInDate(rs.getDate("check_in_date"));
        e.setStatus(rs.getString("status"));
        long cg = rs.getLong("caregiver_id");
        e.setCaregiverId(rs.wasNull() ? null : cg);
        long bed = rs.getLong("bed_id");
        e.setBedId(rs.wasNull() ? null : bed);
        e.setNote(rs.getString("note"));
        e.setCreatedAt(rs.getTimestamp("created_at"));
        e.setUpdatedAt(rs.getTimestamp("updated_at"));
        return e;
    }
}

