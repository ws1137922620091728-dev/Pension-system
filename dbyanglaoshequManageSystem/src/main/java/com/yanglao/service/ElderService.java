package com.yanglao.service;

import com.yanglao.dao.ElderDao;
import com.yanglao.dao.ProcedureDao;
import com.yanglao.entity.Elder;

import java.util.List;

public class ElderService {
    private final ElderDao elderDao = new ElderDao();
    private final ProcedureDao procedureDao = new ProcedureDao();

    public List<Elder> listAll() {
        return elderDao.listAll();
    }

    public List<Elder> listByCaregiver(long caregiverId) {
        return elderDao.listByCaregiver(caregiverId);
    }

    public Elder findById(long id) {
        return elderDao.findById(id);
    }

    public long add(Elder e) {
        return elderDao.insert(e);
    }

    public void update(Elder e) {
        elderDao.update(e);
    }

    public void delete(long id) {
        elderDao.delete(id);
    }

    public void assignBed(long elderId, long bedId) {
        procedureDao.assignBed(elderId, bedId);
    }

    public void checkout(long elderId) {
        procedureDao.checkoutElder(elderId);
    }
}

