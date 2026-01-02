package com.yanglao.ui;

import com.yanglao.dao.BedDao;
import com.yanglao.dao.RoomDao;
import com.yanglao.entity.Bed;
import com.yanglao.entity.Room;
import com.yanglao.service.ElderService;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AssignBedDialog extends JDialog {
    private final long elderId;
    private boolean saved = false;

    private final JComboBox<Object> bedCombo = new JComboBox<>();
    private final ElderService elderService = new ElderService();

    public AssignBedDialog(Window owner, long elderId) {
        super(owner, "分配床位", ModalityType.APPLICATION_MODAL);
        this.elderId = elderId;

        setSize(560, 220);
        setMinimumSize(new Dimension(560, 220));
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        // 加载空闲床位
        List<Bed> freeBeds = new BedDao().listFreeBeds();
        List<Room> rooms = new RoomDao().listAll();
        Map<Long, Room> roomMap = new HashMap<>();
        for (Room r : rooms) roomMap.put(r.getId(), r);

        for (Bed b : freeBeds) {
            bedCombo.addItem(b);
        }

        bedCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                         boolean isSelected, boolean cellHasFocus) {
                if (value instanceof Bed) {
                    Bed b = (Bed) value;
                    Room r = roomMap.get(b.getRoomId());
                    String roomInfo = r == null ? "未知房间" : r.getBuilding() + "-" + r.getFloorNo() + "-" + r.getRoomNo();
                    value = roomInfo + " / " + b.getBedNo() + " (ID: " + b.getId() + ")";
                }
                return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            }
        });

        JPanel mainPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        mainPanel.add(new JLabel("选择空闲床位:"));
        mainPanel.add(bedCombo);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = new JButton("确定");
        JButton cancelBtn = new JButton("取消");

        saveBtn.addActionListener(e -> onSave());
        cancelBtn.addActionListener(e -> dispose());

        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        add(mainPanel, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void onSave() {
        Object selected = bedCombo.getSelectedItem();
        if (selected instanceof Bed) {
            long bedId = ((Bed) selected).getId();
            try {
                elderService.assignBed(elderId, bedId);
                saved = true;
                dispose();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "分配失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "请选择一个床位", "提示", JOptionPane.WARNING_MESSAGE);
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
