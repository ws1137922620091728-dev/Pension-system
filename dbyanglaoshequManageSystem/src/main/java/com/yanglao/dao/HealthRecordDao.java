package com.yanglao.dao;

import com.yanglao.db.DBUtil;
import com.yanglao.entity.HealthRecord;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HealthRecordDao {

    public long insert(HealthRecord r) {
        String sql = "INSERT INTO t_health_record(elder_id, caregiver_id, record_date, blood_pressure, heart_rate, temperature, blood_sugar, remark) " +
                "VALUES(?,?,NOW(),?,?,?,?,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, r.getElderId());
            if (r.getCaregiverId() != null) ps.setLong(2, r.getCaregiverId()); else ps.setNull(2, Types.BIGINT);
            ps.setString(3, r.getBloodPressure());
            if (r.getHeartRate() != null) ps.setInt(4, r.getHeartRate()); else ps.setNull(4, Types.INTEGER);
            if (r.getTemperature() != null) ps.setDouble(5, r.getTemperature()); else ps.setNull(5, Types.DECIMAL);
            if (r.getBloodSugar() != null) ps.setDouble(6, r.getBloodSugar()); else ps.setNull(6, Types.DECIMAL);
            ps.setString(7, r.getRemark());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<HealthRecord> listByElder(long elderId) {
        String sql = "SELECT * FROM t_health_record WHERE elder_id=? ORDER BY record_date DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, elderId);
            try (ResultSet rs = ps.executeQuery()) {
                List<HealthRecord> list = new ArrayList<>();
                while (rs.next()) {
                    HealthRecord r = new HealthRecord();
                    r.setId(rs.getLong("id"));
                    r.setElderId(rs.getLong("elder_id"));
                    long cg = rs.getLong("caregiver_id");
                    r.setCaregiverId(rs.wasNull() ? null : cg);
                    r.setRecordDate(rs.getTimestamp("record_date"));
                    r.setBloodPressure(rs.getString("blood_pressure"));
                    int hr = rs.getInt("heart_rate");
                    r.setHeartRate(rs.wasNull() ? null : hr);
                    double t = rs.getDouble("temperature");
                    r.setTemperature(rs.wasNull() ? null : t);
                    double bs = rs.getDouble("blood_sugar");
                    r.setBloodSugar(rs.wasNull() ? null : bs);
                    r.setRemark(rs.getString("remark"));
                    list.add(r);
                }
                return list;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}

