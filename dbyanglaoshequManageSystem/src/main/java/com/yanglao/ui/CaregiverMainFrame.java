package com.yanglao.ui;

import com.yanglao.entity.Caregiver;

import javax.swing.*;
import java.awt.*;

public class CaregiverMainFrame extends JFrame {
    private final Caregiver caregiver;   // 保留：用于后续扩展或调试
    // 通过构造函数初始化后，在 ProfileDialog 中用于显示/修改当前护工信息

    public CaregiverMainFrame(Caregiver caregiver) {
        this.caregiver = caregiver;
        setTitle("养老社区管理系统 - 护工: " + caregiver.getName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1366, 850);
        setMinimumSize(new Dimension(1200, 760));
        setLocationRelativeTo(null);

        ElderManagePanel elderPanel = new ElderManagePanel(false, caregiver);
        HealthPanel healthPanel = new HealthPanel(caregiver);
        NursingPanel nursingPanel = new NursingPanel(caregiver);

        // 老人数据发生变化（新增/编辑/删除/分配床位/退住）时，立即刷新下拉框
        elderPanel.setDataChangedListener(() -> {
            healthPanel.reloadElders();
            nursingPanel.reloadElders();
        });

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("老人信息管理", elderPanel);
        tabs.addTab("健康档案", healthPanel);
        tabs.addTab("护理记录", nursingPanel);
        tabs.addTab("房间/床位", new RoomBedPanel());

        // 切换到健康/护理tab时也刷新一次，避免外部变更导致不同步
        tabs.addChangeListener(e -> {
            Component c = tabs.getSelectedComponent();
            if (c == healthPanel) {
                healthPanel.reloadElders();
            } else if (c == nursingPanel) {
                nursingPanel.reloadElders();
            }
        });

        add(tabs, BorderLayout.CENTER);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton profileBtn = new JButton("信息修改");
        JButton logout = new JButton("退出登录");

        profileBtn.addActionListener(e -> new ProfileDialog(this, caregiver).setVisible(true));
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        top.add(new JLabel("当前护工：" + caregiver.getName() + "（" + caregiver.getUsername() + "）"));
        top.add(profileBtn);
        top.add(logout);
        add(top, BorderLayout.NORTH);
    }
}
