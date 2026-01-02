package com.yanglao.ui;

import com.yanglao.entity.Caregiver;
import com.yanglao.service.CaregiverService;

import javax.swing.*;
import java.awt.*;

public class ProfileDialog extends JDialog {
    private final JTextField nameField = new JTextField(20);
    private final JComboBox<String> genderCombo = new JComboBox<>(new String[]{"男", "女", "其他"});
    private final JTextField phoneField = new JTextField(20);
    private final JTextField idCardField = new JTextField(20);

    private final JButton saveBtn = new JButton("保存");
    private final JButton cancelBtn = new JButton("取消");

    private final CaregiverService caregiverService = new CaregiverService();
    private final Caregiver caregiver;

    public ProfileDialog(Frame owner, Caregiver caregiver) {
        super(owner, "护工信息修改", true);
        this.caregiver = caregiver;

        setSize(620, 360);
        setMinimumSize(new Dimension(620, 360));
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 12, 10, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        nameField.setText(caregiver.getName());
        genderCombo.setSelectedItem(caregiver.getGender() == null ? "其他" : caregiver.getGender());
        phoneField.setText(caregiver.getPhone());
        idCardField.setText(caregiver.getIdCard());

        int row = 0;
        addRow(form, gbc, row++, "姓名:", nameField);
        addRow(form, gbc, row++, "性别:", genderCombo);
        addRow(form, gbc, row++, "电话:", phoneField);
        addRow(form, gbc, row++, "身份证:", idCardField);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btns.add(saveBtn);
        btns.add(cancelBtn);

        saveBtn.addActionListener(e -> onSave());
        cancelBtn.addActionListener(e -> dispose());

        add(form, BorderLayout.CENTER);
        add(btns, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(saveBtn);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent comp) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.gridy = row; gbc.weightx = 1;
        panel.add(comp, gbc);
    }

    private void onSave() {
        caregiver.setName(nameField.getText().trim());
        caregiver.setGender((String) genderCombo.getSelectedItem());
        caregiver.setPhone(phoneField.getText().trim());
        caregiver.setIdCard(idCardField.getText().trim());

        try {
            caregiverService.updateProfile(caregiver);
            JOptionPane.showMessageDialog(this, "保存成功");
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "保存失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
}

