package com.yanglao.ui;

import com.yanglao.entity.Caregiver;
import com.yanglao.entity.Elder;
import com.yanglao.entity.HealthRecord;
import com.yanglao.service.ElderService;
import com.yanglao.service.HealthService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class HealthPanel extends JPanel {
    private final Caregiver caregiver;
    private final ElderService elderService = new ElderService();
    private final HealthService healthService = new HealthService();

    private final JComboBox<Elder> elderCombo = new JComboBox<>();
    private final JCheckBox showAllCheck = new JCheckBox("显示全部老人");

    private final JTextField bpField = new JTextField(10);
    private final JTextField hrField = new JTextField(6);
    private final JTextField tempField = new JTextField(6);
    private final JTextField sugarField = new JTextField(6);
    private final JTextField remarkField = new JTextField(20);

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "记录时间", "血压", "心率", "体温", "血糖", "备注"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final SimpleDateFormat dtf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public HealthPanel(Caregiver caregiver) {
        this.caregiver = caregiver;
        setLayout(new BorderLayout());

        TableUIUtil.applyRowHeight(table);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("选择老人:"));
        top.add(elderCombo);
        top.add(showAllCheck);

        JButton refreshBtn = new JButton("刷新");
        refreshBtn.addActionListener(e -> {
            reloadElders();
            refreshList();
        });
        top.add(refreshBtn);
        add(top, BorderLayout.NORTH);

        showAllCheck.addActionListener(e -> {
            reloadElders();
            refreshList();
        });

        elderCombo.addActionListener(e -> refreshList());

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int r = 0;
        addRow(bottom, gbc, r++, "血压:", bpField);
        addRow(bottom, gbc, r++, "心率:", hrField);
        addRow(bottom, gbc, r++, "体温:", tempField);
        addRow(bottom, gbc, r++, "血糖:", sugarField);
        addRow(bottom, gbc, r++, "备注:", remarkField);

        JButton addBtn = new JButton("添加健康记录");
        gbc.gridx = 0;
        gbc.gridy = r;
        gbc.gridwidth = 2;
        bottom.add(addBtn, gbc);

        addBtn.addActionListener(e -> onAdd());
        add(bottom, BorderLayout.SOUTH);

        showAllCheck.setSelected(false);
        reloadElders();
        refreshList();
    }

    public void reloadElders() {
        loadElders(false);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.weightx = 1;
        panel.add(comp, gbc);
    }

    private void loadElders(boolean silent) {
        Elder keep = (Elder) elderCombo.getSelectedItem();
        elderCombo.removeAllItems();

        List<Elder> elders;
        if (showAllCheck.isSelected()) {
            elders = elderService.listAll();
        } else {
            elders = elderService.listByCaregiver(caregiver.getId());
        }

        for (Elder e : elders) elderCombo.addItem(e);

        if (keep != null && keep.getId() != null) {
            for (int i = 0; i < elderCombo.getItemCount(); i++) {
                Elder e = elderCombo.getItemAt(i);
                if (e != null && keep.getId().equals(e.getId())) {
                    elderCombo.setSelectedIndex(i);
                    return;
                }
            }
        }

        if (elderCombo.getItemCount() > 0) {
            elderCombo.setSelectedIndex(0);
        } else if (!silent) {
            JOptionPane.showMessageDialog(this,
                    "当前没有分配给该护工的老人。\n\n解决方法：\n1) 勾选【显示全部老人】\n2) 或者让管理员分配老人给你",
                    "提示", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private Elder selectedElder() {
        Object o = elderCombo.getSelectedItem();
        return (o instanceof Elder) ? (Elder) o : null;
    }

    private void refreshList() {
        model.setRowCount(0);
        Elder elder = selectedElder();
        if (elder == null) return;

        List<HealthRecord> list = healthService.listByElder(elder.getId());
        for (HealthRecord r : list) {
            model.addRow(new Object[]{
                    r.getId(),
                    r.getRecordDate() == null ? "" : dtf.format(r.getRecordDate()),
                    r.getBloodPressure(),
                    r.getHeartRate(),
                    r.getTemperature(),
                    r.getBloodSugar(),
                    r.getRemark()
            });
        }
        TableUIUtil.applyRowHeight(table);
    }

    private void onAdd() {
        Elder elder = selectedElder();
        if (elder == null) {
            JOptionPane.showMessageDialog(this, "请先选择老人");
            return;
        }

        try {
            HealthRecord r = new HealthRecord();
            r.setElderId(elder.getId());
            r.setCaregiverId(caregiver.getId());
            r.setBloodPressure(bpField.getText().trim());

            String hr = hrField.getText().trim();
            r.setHeartRate(hr.isEmpty() ? null : Integer.parseInt(hr));

            String temp = tempField.getText().trim();
            r.setTemperature(temp.isEmpty() ? null : Double.parseDouble(temp));

            String sugar = sugarField.getText().trim();
            r.setBloodSugar(sugar.isEmpty() ? null : Double.parseDouble(sugar));

            r.setRemark(remarkField.getText().trim());

            healthService.add(r);

            bpField.setText("");
            hrField.setText("");
            tempField.setText("");
            sugarField.setText("");
            remarkField.setText("");

            refreshList();

        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "心率/体温/血糖请输入数字", "错误", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "添加失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
}
