package com.yanglao.ui;

import com.yanglao.service.AuthService;

import javax.swing.*;
import java.awt.*;

public class RegisterDialog extends JDialog {
    private final JTextField usernameField = new JTextField(28);
    private final JPasswordField passwordField = new JPasswordField(28);
    private final JTextField nameField = new JTextField(28);
    private final JComboBox<String> genderCombo = new JComboBox<>(new String[]{"男", "女", "其他"});
    private final JTextField phoneField = new JTextField(28);
    private final JTextField idCardField = new JTextField(28);

    private final JButton okBtn = new JButton("注册");
    private final JButton cancelBtn = new JButton("取消");

    private final AuthService authService = new AuthService();

    public RegisterDialog(Frame owner) {
        super(owner, "注册护工账号", true);
        setSize(760, 520);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(14, 16, 14, 16);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        addRow(form, gbc, row++, "用户名:", usernameField);
        addRow(form, gbc, row++, "密码:", passwordField);
        addRow(form, gbc, row++, "姓名:", nameField);
        addRow(form, gbc, row++, "性别:", genderCombo);
        addRow(form, gbc, row++, "电话:", phoneField);
        addRow(form, gbc, row++, "身份证:", idCardField);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        btns.add(okBtn);
        btns.add(cancelBtn);

        okBtn.addActionListener(e -> onOk());
        cancelBtn.addActionListener(e -> dispose());


        add(form, BorderLayout.CENTER);
        add(btns, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(okBtn);

        setMinimumSize(new Dimension(760, 520));
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent comp) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.gridy = row; gbc.weightx = 1;
        panel.add(comp, gbc);
    }

    private void onOk() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String name = nameField.getText().trim();
        String gender = (String) genderCombo.getSelectedItem();
        String phone = phoneField.getText().trim();
        String idCard = idCardField.getText().trim();

        try {
            authService.registerCaregiver(username, password, name, gender, phone, idCard);
            JOptionPane.showMessageDialog(this, "注册成功，请登录");
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "注册失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
}

