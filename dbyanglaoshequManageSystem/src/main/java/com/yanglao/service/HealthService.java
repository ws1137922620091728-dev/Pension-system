package com.yanglao.service;

import com.yanglao.dao.HealthRecordDao;
import com.yanglao.entity.HealthRecord;

import java.util.List;

public class HealthService {
    private final HealthRecordDao dao = new HealthRecordDao();

    public long add(HealthRecord r) {
        return dao.insert(r);
    }

    public List<HealthRecord> listByElder(long elderId) {
        return dao.listByElder(elderId);
    }
}

