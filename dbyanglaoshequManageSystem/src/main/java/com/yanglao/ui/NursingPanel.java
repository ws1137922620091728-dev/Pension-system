package com.yanglao.ui;

import com.yanglao.entity.Caregiver;
import com.yanglao.entity.Elder;
import com.yanglao.entity.NursingRecord;
import com.yanglao.service.ElderService;
import com.yanglao.service.NursingService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class NursingPanel extends JPanel {
    private final Caregiver caregiver;
    private final ElderService elderService = new ElderService();
    private final NursingService nursingService = new NursingService();

    private final JComboBox<Elder> elderCombo = new JComboBox<>();
    private final JCheckBox showAllCheck = new JCheckBox("显示全部老人");

    private final JTextArea contentArea = new JTextArea(4, 30);
    private final JTextField remarkField = new JTextField(20);

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "记录时间", "内容", "备注"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final SimpleDateFormat dtf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public NursingPanel(Caregiver caregiver) {
        this.caregiver = caregiver;
        setLayout(new BorderLayout());

        TableUIUtil.applyRowHeight(table);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("选择老人:"));
        top.add(elderCombo);
        top.add(showAllCheck);

        JButton refreshBtn = new JButton("刷新");
        refreshBtn.addActionListener(e -> {
            loadElders(false);
            refreshList();
        });
        top.add(refreshBtn);
        add(top, BorderLayout.NORTH);

        showAllCheck.addActionListener(e -> {
            loadElders(false);
            refreshList();
        });

        elderCombo.addActionListener(e -> refreshList());

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int r = 0;
        gbc.gridx = 0;
        gbc.gridy = r;
        gbc.weightx = 0;
        bottom.add(new JLabel("护理内容*:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = r++;
        gbc.weightx = 1;
        bottom.add(new JScrollPane(contentArea), gbc);

        gbc.gridx = 0;
        gbc.gridy = r;
        gbc.weightx = 0;
        bottom.add(new JLabel("备注:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = r++;
        gbc.weightx = 1;
        bottom.add(remarkField, gbc);

        JButton addBtn = new JButton("添加护理记录");
        gbc.gridx = 0;
        gbc.gridy = r;
        gbc.gridwidth = 2;
        bottom.add(addBtn, gbc);

        addBtn.addActionListener(e -> onAdd());

        add(bottom, BorderLayout.SOUTH);

        showAllCheck.setSelected(false);
        loadElders(false);
        refreshList();
    }

    /**
     * 供外部（切换Tab）调用，重新加载老人列表。
     */
    public void reloadElders() {
        loadElders(true);
    }

    /**
     * @param silent true=不弹提示（比如Tab切换自动刷新），false=用户主动刷新时可提示
     */
    private void loadElders(boolean silent) {
        Elder keep = (Elder) elderCombo.getSelectedItem();

        elderCombo.removeAllItems();

        List<Elder> elders;
        if (showAllCheck.isSelected()) {
            elders = elderService.listAll();
        } else {
            elders = elderService.listByCaregiver(caregiver.getId());
        }

        for (Elder e : elders) {
            elderCombo.addItem(e);
        }

        // 尝试保持之前选中项
        if (keep != null) {
            for (int i = 0; i < elderCombo.getItemCount(); i++) {
                Elder e = elderCombo.getItemAt(i);
                if (e != null && keep.getId() != null && keep.getId().equals(e.getId())) {
                    elderCombo.setSelectedIndex(i);
                    return;
                }
            }
        }

        if (elderCombo.getItemCount() > 0) {
            elderCombo.setSelectedIndex(0);
        } else if (!silent) {
            JOptionPane.showMessageDialog(this,
                    "当前没有分配给该护工的老人。\n\n解决方法：\n1) 勾选【显示全部老人】\n2) 或者让管理员在【老人管理】里把老人分配给你",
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

        List<NursingRecord> list = nursingService.listByElder(elder.getId());
        for (NursingRecord r : list) {
            model.addRow(new Object[]{
                    r.getId(),
                    r.getRecordTime() == null ? "" : dtf.format(r.getRecordTime()),
                    r.getContent(),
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
        String content = contentArea.getText().trim();
        if (content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "护理内容不能为空");
            return;
        }

        try {
            NursingRecord r = new NursingRecord();
            r.setElderId(elder.getId());
            r.setCaregiverId(caregiver.getId());
            r.setContent(content);
            r.setRemark(remarkField.getText().trim());

            nursingService.add(r);

            contentArea.setText("");
            remarkField.setText("");
            refreshList();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "添加失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
}
