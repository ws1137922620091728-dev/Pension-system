package com.yanglao.dao;

import com.yanglao.db.DBUtil;

import java.sql.CallableStatement;
import java.sql.Connection;

public class ProcedureDao {
    public void assignBed(long elderId, long bedId) {
        try (Connection conn = DBUtil.getConnection();
             CallableStatement cs = conn.prepareCall("{call sp_assign_bed(?,?)}")) {
            cs.setLong(1, elderId);
            cs.setLong(2, bedId);
            cs.execute();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void checkoutElder(long elderId) {
        try (Connection conn = DBUtil.getConnection();
             CallableStatement cs = conn.prepareCall("{call sp_checkout_elder(?)}")) {
            cs.setLong(1, elderId);
            cs.execute();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

