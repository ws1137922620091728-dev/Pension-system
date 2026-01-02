package com.yanglao.ui;

import com.yanglao.entity.Admin;
import com.yanglao.entity.Caregiver;
import com.yanglao.service.AuthService;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final JTextField usernameField = new JTextField(26);
    private final JPasswordField passwordField = new JPasswordField(26);
    private final JComboBox<String> roleCombo = new JComboBox<>(new String[]{"管理员", "护工"});
    private final JButton loginBtn = new JButton("登录");
    private final JButton registerBtn = new JButton("注册护工账号");
    private final AuthService authService = new AuthService();

    public LoginFrame() {
        setTitle("养老社区管理系统 - 登录");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(560, 380);
        setMinimumSize(new Dimension(560, 380));
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 12, 10, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 角色选择
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(new JLabel("请选择登录角色:"), gbc);
        gbc.gridx = 2; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(roleCombo, gbc);

        // 用户名
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        panel.add(new JLabel("用户名:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.gridwidth = 3;
        panel.add(usernameField, gbc);

        // 密码
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("密码:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.gridwidth = 3;
        panel.add(passwordField, gbc);

        // 按钮
        gbc.gridx = 1; gbc.gridy = 3; gbc.gridwidth = 1;
        panel.add(loginBtn, gbc);
        gbc.gridx = 2; gbc.gridy = 3;
        panel.add(registerBtn, gbc);

        // 事件监听
        loginBtn.addActionListener(e -> login());
        registerBtn.addActionListener(e -> new RegisterDialog(this).setVisible(true));
        getRootPane().setDefaultButton(loginBtn);

        add(panel);
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String role = (String) roleCombo.getSelectedItem();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "用户名和密码不能为空", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            if ("管理员".equals(role)) {
                Admin admin = authService.loginAdmin(username, password);
                if (admin != null) {
                    dispose();
                    new AdminMainFrame(admin).setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this, "用户名或密码错误", "登录失败", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                Caregiver caregiver = authService.loginCaregiver(username, password);
                if (caregiver != null) {
                    dispose();
                    new CaregiverMainFrame(caregiver).setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this, "用户名或密码错误，或账号被禁用", "登录失败", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "登录失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}

