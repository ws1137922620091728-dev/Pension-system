package com.yanglao.dao;

import com.yanglao.db.DBUtil;
import com.yanglao.entity.Room;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomDao {

    public long insert(Room r) {
        String sql = "INSERT INTO t_room(building, floor_no, room_no, room_type, bed_count, status) VALUES(?,?,?,?,?,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, r.getBuilding());
            ps.setInt(2, r.getFloorNo());
            ps.setString(3, r.getRoomNo());
            ps.setString(4, r.getRoomType());
            ps.setInt(5, r.getBedCount());
            ps.setString(6, r.getStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Room> listAll() {
        String sql = "SELECT * FROM t_room ORDER BY building, floor_no, room_no";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Room> list = new ArrayList<>();
            while (rs.next()) {
                Room r = new Room();
                r.setId(rs.getLong("id"));
                r.setBuilding(rs.getString("building"));
                r.setFloorNo(rs.getInt("floor_no"));
                r.setRoomNo(rs.getString("room_no"));
                r.setRoomType(rs.getString("room_type"));
                r.setBedCount(rs.getInt("bed_count"));
                r.setStatus(rs.getString("status"));
                list.add(r);
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}

