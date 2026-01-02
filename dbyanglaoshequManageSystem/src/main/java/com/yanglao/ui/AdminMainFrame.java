package com.yanglao.ui;

import com.yanglao.entity.Admin;

import javax.swing.*;
import java.awt.*;

public class AdminMainFrame extends JFrame {
    // 该字段被保留，以便后续扩展功能时使用
    @SuppressWarnings("unused")
    private final Admin admin;

    public AdminMainFrame(Admin admin) {
        this.admin = admin;
        setTitle("养老社区管理系统 - 管理员: " + admin.getUsername());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1100, 720));
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("护工管理", new CaregiverManagePanel());
        tabs.addTab("老人管理", new ElderManagePanel(true, null));

        add(tabs, BorderLayout.CENTER);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton logout = new JButton("退出登录");
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        top.add(new JLabel("当前管理员：" + admin.getUsername()));
        top.add(logout);
        add(top, BorderLayout.NORTH);
    }
}

