package com.yanglao.ui;

import com.yanglao.entity.Caregiver;
import com.yanglao.service.CaregiverService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CaregiverManagePanel extends JPanel {
    private final CaregiverService caregiverService = new CaregiverService();

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "用户名", "姓名", "性别", "电话", "身份证", "状态"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);

    public CaregiverManagePanel() {
        setLayout(new BorderLayout());

        // 强制表格行高跟字体走，避免管理员端“挤成一条线”
        TableUIUtil.applyRowHeight(table);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshBtn = new JButton("刷新");
        JButton enableBtn = new JButton("启用");
        JButton disableBtn = new JButton("禁用");

        refreshBtn.addActionListener(e -> refresh());
        enableBtn.addActionListener(e -> changeStatus("启用"));
        disableBtn.addActionListener(e -> changeStatus("禁用"));

        top.add(refreshBtn);
        top.add(enableBtn);
        top.add(disableBtn);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        refresh();
    }

    private void refresh() {
        model.setRowCount(0);
        List<Caregiver> list = caregiverService.listAll();
        for (Caregiver c : list) {
            model.addRow(new Object[]{
                    c.getId(),
                    c.getUsername(),
                    c.getName(),
                    c.getGender(),
                    c.getPhone(),
                    c.getIdCard(),
                    c.getStatus()
            });
        }
        TableUIUtil.applyRowHeight(table);
    }

    private void changeStatus(String status) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请选择一行");
            return;
        }
        long id = Long.parseLong(String.valueOf(model.getValueAt(row, 0)));
        caregiverService.setStatus(id, status);
        refresh();
    }
}
