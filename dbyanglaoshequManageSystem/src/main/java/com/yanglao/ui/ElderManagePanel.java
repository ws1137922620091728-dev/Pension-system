package com.yanglao.ui;

import com.yanglao.entity.Caregiver;
import com.yanglao.entity.Elder;
import com.yanglao.service.ElderService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class ElderManagePanel extends JPanel {
    public interface ElderDataChangedListener {
        void onElderDataChanged();
    }

    private final ElderService elderService = new ElderService();
    private final boolean isAdmin;
    private final Caregiver caregiver;
    private ElderDataChangedListener dataChangedListener;

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "姓名", "性别", "生日", "电话", "紧急联系人", "紧急电话", "入住日期", "状态", "护工ID", "床位ID"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");

    public ElderManagePanel(boolean isAdmin, Caregiver caregiver) {
        this.isAdmin = isAdmin;
        this.caregiver = caregiver;

        setLayout(new BorderLayout());

        // 强制把本表格行高设置为“字体高度 + padding”，不依赖全局UIManager
        applyTableRowHeight(table);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshBtn = new JButton("刷新");
        JButton addBtn = new JButton("新增");
        // JButton quickAddBtn = new JButton("快速新增老人");
        JButton editBtn = new JButton("编辑");
        JButton delBtn = new JButton("删除");
        JButton assignBedBtn = new JButton("分配床位");
        JButton checkoutBtn = new JButton("退住");

        refreshBtn.addActionListener(e -> refresh());
        addBtn.addActionListener(e -> onAdd());
        editBtn.addActionListener(e -> onEdit());
        delBtn.addActionListener(e -> onDelete());
        assignBedBtn.addActionListener(e -> onAssignBed());
        checkoutBtn.addActionListener(e -> onCheckout());

        top.add(refreshBtn);
        top.add(addBtn);
        top.add(editBtn);
        top.add(delBtn);
        top.add(assignBedBtn);
        top.add(checkoutBtn);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        refresh();
    }

    private static void applyTableRowHeight(JTable table) {
        Font f = table.getFont();
        if (f == null) return;
        int h = f.getSize() + 10;
        if (h < 24) h = 24;
        table.setRowHeight(h);
    }

    public void setDataChangedListener(ElderDataChangedListener listener) {
        this.dataChangedListener = listener;
    }

    private void notifyChanged() {
        if (dataChangedListener != null) {
            dataChangedListener.onElderDataChanged();
        }
    }

    private void refresh() {
        model.setRowCount(0);
        List<Elder> list = isAdmin ? elderService.listAll() : elderService.listByCaregiver(caregiver.getId());
        for (Elder e : list) {
            model.addRow(new Object[]{
                    e.getId(), e.getName(), e.getGender(),
                    e.getBirthday() == null ? "" : df.format(e.getBirthday()),
                    e.getPhone(), e.getEmergencyContact(), e.getEmergencyPhone(),
                    e.getCheckInDate() == null ? "" : df.format(e.getCheckInDate()),
                    e.getStatus(), e.getCaregiverId(), e.getBedId()
            });
        }
        // 重新设置一次（有些LAF会在模型变化后重置UI）
        applyTableRowHeight(table);
    }

    private Long selectedElderId() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        return Long.parseLong(String.valueOf(model.getValueAt(row, 0)));
    }

    private void onAdd() {
        ElderEditDialog dlg = new ElderEditDialog(SwingUtilities.getWindowAncestor(this), isAdmin, caregiver, null);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            refresh();
            notifyChanged();
        }
    }


    private void onEdit() {
        Long id = selectedElderId();
        if (id == null) {
            JOptionPane.showMessageDialog(this, "请选择一行");
            return;
        }
        Elder elder = elderService.findById(id);
        ElderEditDialog dlg = new ElderEditDialog(SwingUtilities.getWindowAncestor(this), isAdmin, caregiver, elder);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            refresh();
            notifyChanged();
        }
    }

    private void onDelete() {
        Long id = selectedElderId();
        if (id == null) {
            JOptionPane.showMessageDialog(this, "请选择一行");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "确认删除该老人？", "提示", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            elderService.delete(id);
            refresh();
            notifyChanged();
        }
    }

    private void onAssignBed() {
        Long id = selectedElderId();
        if (id == null) {
            JOptionPane.showMessageDialog(this, "请选择一行");
            return;
        }
        AssignBedDialog dlg = new AssignBedDialog(SwingUtilities.getWindowAncestor(this), id);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            refresh();
            notifyChanged();
        }
    }

    private void onCheckout() {
        Long id = selectedElderId();
        if (id == null) {
            JOptionPane.showMessageDialog(this, "请选择一行");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "确认退住？会释放床位", "提示", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            elderService.checkout(id);
            refresh();
            notifyChanged();
        }
    }
}
