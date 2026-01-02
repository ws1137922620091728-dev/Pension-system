package com.yanglao.dao;

import com.yanglao.db.DBUtil;
import com.yanglao.entity.Bed;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BedDao {

    public long insert(Bed b) {
        String sql = "INSERT INTO t_bed(room_id, bed_no, status) VALUES(?,?,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, b.getRoomId());
            ps.setString(2, b.getBedNo());
            ps.setString(3, b.getStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Bed> listByRoom(long roomId) {
        String sql = "SELECT * FROM t_bed WHERE room_id=? ORDER BY bed_no";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, roomId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Bed> list = new ArrayList<>();
                while (rs.next()) {
                    Bed b = new Bed();
                    b.setId(rs.getLong("id"));
                    b.setRoomId(rs.getLong("room_id"));
                    b.setBedNo(rs.getString("bed_no"));
                    b.setStatus(rs.getString("status"));
                    list.add(b);
                }
                return list;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Bed> listFreeBeds() {
        String sql = "SELECT * FROM t_bed WHERE status='空闲' ORDER BY room_id, bed_no";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Bed> list = new ArrayList<>();
            while (rs.next()) {
                Bed b = new Bed();
                b.setId(rs.getLong("id"));
                b.setRoomId(rs.getLong("room_id"));
                b.setBedNo(rs.getString("bed_no"));
                b.setStatus(rs.getString("status"));
                list.add(b);
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}

