package com.yanglao.service;

import com.yanglao.dao.AdminDao;
import com.yanglao.dao.CaregiverDao;
import com.yanglao.entity.Admin;
import com.yanglao.entity.Caregiver;
import com.yanglao.util.HashUtil;

public class AuthService {
    private final AdminDao adminDao = new AdminDao();
    private final CaregiverDao caregiverDao = new CaregiverDao();

    public Admin loginAdmin(String username, String passwordPlain) {
        Admin a = adminDao.findByUsername(username);
        if (a == null) return null;
        String md5 = HashUtil.md5(passwordPlain);
        return md5.equalsIgnoreCase(a.getPasswordHash()) ? a : null;
    }

    public Caregiver loginCaregiver(String username, String passwordPlain) {
        Caregiver c = caregiverDao.findByUsername(username);
        if (c == null) return null;
        if (!"启用".equals(c.getStatus())) return null;
        String md5 = HashUtil.md5(passwordPlain);
        return md5.equalsIgnoreCase(c.getPasswordHash()) ? c : null;
    }

    public long registerCaregiver(String username, String passwordPlain, String name, String gender, String phone, String idCard) {
        if (username == null || username.trim().isEmpty()) throw new IllegalArgumentException("用户名不能为空");
        if (passwordPlain == null || passwordPlain.length() < 3) throw new IllegalArgumentException("密码太短");
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("姓名不能为空");

        Caregiver exists = caregiverDao.findByUsername(username);
        if (exists != null) throw new IllegalArgumentException("用户名已存在");

        Caregiver c = new Caregiver();
        c.setUsername(username.trim());
        c.setPasswordHash(HashUtil.md5(passwordPlain));
        c.setName(name.trim());
        c.setGender(gender == null ? "其他" : gender);
        c.setPhone(phone);
        c.setIdCard(idCard);
        c.setStatus("启用");
        return caregiverDao.insert(c);
    }
}

