package com.yanglao.dao;

import com.yanglao.db.DBUtil;
import com.yanglao.entity.NursingRecord;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NursingRecordDao {

    public long insert(NursingRecord r) {
        String sql = "INSERT INTO t_nursing_record(elder_id, caregiver_id, record_time, content, remark) VALUES(?,?,NOW(),?,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, r.getElderId());
            if (r.getCaregiverId() != null) ps.setLong(2, r.getCaregiverId()); else ps.setNull(2, Types.BIGINT);
            ps.setString(3, r.getContent());
            ps.setString(4, r.getRemark());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<NursingRecord> listByElder(long elderId) {
        String sql = "SELECT * FROM t_nursing_record WHERE elder_id=? ORDER BY record_time DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, elderId);
            try (ResultSet rs = ps.executeQuery()) {
                List<NursingRecord> list = new ArrayList<>();
                while (rs.next()) {
                    NursingRecord r = new NursingRecord();
                    r.setId(rs.getLong("id"));
                    r.setElderId(rs.getLong("elder_id"));
                    long cg = rs.getLong("caregiver_id");
                    r.setCaregiverId(rs.wasNull() ? null : cg);
                    r.setRecordTime(rs.getTimestamp("record_time"));
                    r.setContent(rs.getString("content"));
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

