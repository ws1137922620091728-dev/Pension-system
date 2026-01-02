package com.yanglao.ui;

import com.yanglao.entity.Caregiver;
import com.yanglao.entity.Elder;
import com.yanglao.service.CaregiverService;
import com.yanglao.service.ElderService;

import javax.swing.*;
import java.awt.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;

public class ElderEditDialog extends JDialog {
    private final boolean isAdmin;
    private final Caregiver caregiver;
    private final Elder elder;
    private boolean saved = false;

    private final JTextField nameField = new JTextField(28);
    private final JComboBox<String> genderCombo = new JComboBox<>(new String[]{"男", "女", "其他"});
    private final JTextField birthdayField = new JTextField(18);
    private final JTextField idCardField = new JTextField(28);
    private final JTextField phoneField = new JTextField(20);
    private final JTextField emergencyContactField = new JTextField(20);
    private final JTextField emergencyPhoneField = new JTextField(20);
    private final JTextField checkInDateField = new JTextField(18);
    private final JComboBox<String> statusCombo = new JComboBox<>(new String[]{"在住", "退住"});
    private final JComboBox<Object> caregiverCombo = new JComboBox<>();
    private final JTextArea noteArea = new JTextArea(5, 40);

    private final ElderService elderService = new ElderService();
    private final SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");

    public ElderEditDialog(Window owner, boolean isAdmin, Caregiver caregiver, Elder elder) {
        super(owner, elder == null ? "新增老人" : "编辑老人信息", ModalityType.APPLICATION_MODAL);
        this.isAdmin = isAdmin;
        this.caregiver = caregiver;
        this.elder = elder == null ? new Elder() : elder;

        setSize(900, 820);
        setMinimumSize(new Dimension(900, 820));
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(14, 18, 14, 18);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 加载护工列表（如果是管理员）
        if (isAdmin) {
            new CaregiverService().listAll().forEach(c -> caregiverCombo.addItem(c));
            caregiverCombo.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                             boolean isSelected, boolean cellHasFocus) {
                    if (value instanceof com.yanglao.entity.Caregiver) {
                        com.yanglao.entity.Caregiver c = (com.yanglao.entity.Caregiver) value;
                        value = c.getName() + " (ID: " + c.getId() + ")";
                    }
                    return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                }
            });
        }

        // 初始化字段
        if (elder != null) {
            nameField.setText(this.elder.getName());
            genderCombo.setSelectedItem(this.elder.getGender() == null ? "其他" : this.elder.getGender());
            birthdayField.setText(this.elder.getBirthday() == null ? "" : df.format(this.elder.getBirthday()));
            idCardField.setText(this.elder.getIdCard());
            phoneField.setText(this.elder.getPhone());
            emergencyContactField.setText(this.elder.getEmergencyContact());
            emergencyPhoneField.setText(this.elder.getEmergencyPhone());
            checkInDateField.setText(this.elder.getCheckInDate() == null ? "" : df.format(this.elder.getCheckInDate()));
            statusCombo.setSelectedItem(this.elder.getStatus() == null ? "在住" : this.elder.getStatus());
            if (this.elder.getNote() != null) noteArea.setText(this.elder.getNote());

            if (isAdmin && this.elder.getCaregiverId() != null) {
                for (int i = 0; i < caregiverCombo.getItemCount(); i++) {
                    com.yanglao.entity.Caregiver c = (com.yanglao.entity.Caregiver) caregiverCombo.getItemAt(i);
                    if (c.getId().equals(this.elder.getCaregiverId())) {
                        caregiverCombo.setSelectedIndex(i);
                        break;
                    }
                }
            }
        } else {
            checkInDateField.setText(df.format(new java.util.Date()));
            statusCombo.setSelectedItem("在住");
        }

        int row = 0;
        addField(form, gbc, row++, "姓名*:", nameField);
        addField(form, gbc, row++, "性别:", genderCombo);
        addField(form, gbc, row++, "生日(yyyy-MM-dd):", birthdayField);
        addField(form, gbc, row++, "身份证:", idCardField);
        addField(form, gbc, row++, "电话:", phoneField);
        addField(form, gbc, row++, "紧急联系人:", emergencyContactField);
        addField(form, gbc, row++, "紧急电话:", emergencyPhoneField);
        addField(form, gbc, row++, "入住日期*:", checkInDateField);
        addField(form, gbc, row++, "状态:", statusCombo);

        if (isAdmin) {
            addField(form, gbc, row++, "负责护工:", caregiverCombo);
        }

        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        form.add(new JLabel("备注:"), gbc);

        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        form.add(new JScrollPane(noteArea), gbc);

        // 用ScrollPane包一层，确保窗口再小也能滚动看到全部内容
        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 12));
        JButton saveBtn = new JButton("保存");
        JButton cancelBtn = new JButton("取消");

        saveBtn.addActionListener(e -> onSave());
        cancelBtn.addActionListener(e -> dispose());

        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        add(scroll, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(saveBtn);
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.weightx = 1;
        panel.add(comp, gbc);
    }

    private void onSave() {
        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "姓名不能为空", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (checkInDateField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "入住日期不能为空", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            elder.setName(nameField.getText().trim());
            elder.setGender((String) genderCombo.getSelectedItem());

            try {
                if (!birthdayField.getText().trim().isEmpty()) {
                    elder.setBirthday(df.parse(birthdayField.getText().trim()));
                } else {
                    elder.setBirthday(null);
                }
            } catch (ParseException e) {
                JOptionPane.showMessageDialog(this, "生日格式错误，应为 yyyy-MM-dd", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            elder.setIdCard(idCardField.getText().trim());
            elder.setPhone(phoneField.getText().trim());
            elder.setEmergencyContact(emergencyContactField.getText().trim());
            elder.setEmergencyPhone(emergencyPhoneField.getText().trim());

            try {
                elder.setCheckInDate(df.parse(checkInDateField.getText().trim()));
            } catch (ParseException e) {
                JOptionPane.showMessageDialog(this, "入住日期格式错误，应为 yyyy-MM-dd", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            elder.setStatus((String) statusCombo.getSelectedItem());

            if (isAdmin) {
                Object selected = caregiverCombo.getSelectedItem();
                if (selected instanceof com.yanglao.entity.Caregiver) {
                    elder.setCaregiverId(((com.yanglao.entity.Caregiver) selected).getId());
                } else {
                    elder.setCaregiverId(null);
                }
            } else {
                elder.setCaregiverId(caregiver.getId());
            }

            elder.setNote(noteArea.getText().trim());

            if (elder.getId() == null) {
                elderService.add(elder);
            } else {
                elderService.update(elder);
            }

            saved = true;
            dispose();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "保存失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
