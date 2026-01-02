package com.yanglao.service;

import com.yanglao.dao.NursingRecordDao;
import com.yanglao.entity.NursingRecord;

import java.util.List;

public class NursingService {
    private final NursingRecordDao dao = new NursingRecordDao();

    public long add(NursingRecord r) {
        return dao.insert(r);
    }

    public List<NursingRecord> listByElder(long elderId) {
        return dao.listByElder(elderId);
    }
}

