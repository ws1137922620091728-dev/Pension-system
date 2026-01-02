package com.yanglao.service;

import com.yanglao.dao.CaregiverDao;
import com.yanglao.entity.Caregiver;

import java.util.List;

public class CaregiverService {
    private final CaregiverDao caregiverDao = new CaregiverDao();

    public void updateProfile(Caregiver c) {
        caregiverDao.updateProfile(c);
    }

    public List<Caregiver> listAll() {
        return caregiverDao.listAll();
    }

    public void setStatus(long id, String status) {
        caregiverDao.updateStatus(id, status);
    }
}

