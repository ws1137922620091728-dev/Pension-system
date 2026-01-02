package com.yanglao.ui;

import com.yanglao.dao.BedDao;
import com.yanglao.dao.RoomDao;
import com.yanglao.entity.Bed;
import com.yanglao.entity.Room;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class RoomBedPanel extends JPanel {
    private final RoomDao roomDao = new RoomDao();
    private final BedDao bedDao = new BedDao();

    private final DefaultTableModel roomModel = new DefaultTableModel(
            new Object[]{"房间ID", "楼栋", "楼层", "房间号", "类型", "床位数", "状态"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable roomTable = new JTable(roomModel);

    private final DefaultTableModel bedModel = new DefaultTableModel(
            new Object[]{"床位ID", "房间ID", "床位号", "状态"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable bedTable = new JTable(bedModel);

    public RoomBedPanel() {
        setLayout(new BorderLayout());

        TableUIUtil.applyRowHeight(roomTable, bedTable);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshBtn = new JButton("刷新");
        refreshBtn.addActionListener(e -> refresh());

        JButton addRoomBtn = new JButton("新增房间");
        addRoomBtn.addActionListener(e -> onAddRoom());

        JButton addBedBtn = new JButton("新增床位");
        addBedBtn.addActionListener(e -> onAddBed());

        top.add(refreshBtn);
        top.add(addRoomBtn);
        top.add(addBedBtn);
        add(top, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(roomTable), new JScrollPane(bedTable));
        split.setResizeWeight(0.6);
        add(split, BorderLayout.CENTER);

        roomTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                refreshBeds();
            }
        });

        refresh();
    }

    private void refresh() {
        roomModel.setRowCount(0);
        List<Room> rooms = roomDao.listAll();
        for (Room r : rooms) {
            roomModel.addRow(new Object[]{r.getId(), r.getBuilding(), r.getFloorNo(), r.getRoomNo(), r.getRoomType(), r.getBedCount(), r.getStatus()});
        }
        TableUIUtil.applyRowHeight(roomTable);
        refreshBeds();
    }

    private Long selectedRoomId() {
        int row = roomTable.getSelectedRow();
        if (row < 0) return null;
        return Long.parseLong(String.valueOf(roomModel.getValueAt(row, 0)));
    }

    private void refreshBeds() {
        bedModel.setRowCount(0);
        Long roomId = selectedRoomId();
        if (roomId == null) return;
        List<Bed> beds = bedDao.listByRoom(roomId);
        for (Bed b : beds) {
            bedModel.addRow(new Object[]{b.getId(), b.getRoomId(), b.getBedNo(), b.getStatus()});
        }
        TableUIUtil.applyRowHeight(bedTable);
    }

    private void onAddRoom() {
        JTextField building = new JTextField();
        JTextField floor = new JTextField();
        JTextField roomNo = new JTextField();
        JComboBox<String> type = new JComboBox<>(new String[]{"单人间", "双人间", "多人间"});
        JTextField bedCount = new JTextField();
        JComboBox<String> status = new JComboBox<>(new String[]{"正常", "维修"});

        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("楼栋:")); p.add(building);
        p.add(new JLabel("楼层:")); p.add(floor);
        p.add(new JLabel("房间号:")); p.add(roomNo);
        p.add(new JLabel("类型:")); p.add(type);
        p.add(new JLabel("床位数:")); p.add(bedCount);
        p.add(new JLabel("状态:")); p.add(status);

        int ok = JOptionPane.showConfirmDialog(this, p, "新增房间", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;

        try {
            Room r = new Room();
            r.setBuilding(building.getText().trim());
            r.setFloorNo(Integer.parseInt(floor.getText().trim()));
            r.setRoomNo(roomNo.getText().trim());
            r.setRoomType((String) type.getSelectedItem());
            r.setBedCount(Integer.parseInt(bedCount.getText().trim()));
            r.setStatus((String) status.getSelectedItem());
            roomDao.insert(r);
            refresh();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "新增房间失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onAddBed() {
        Long roomId = selectedRoomId();
        if (roomId == null) {
            JOptionPane.showMessageDialog(this, "请先选择一个房间");
            return;
        }

        JTextField bedNo = new JTextField();
        JComboBox<String> status = new JComboBox<>(new String[]{"空闲", "占用", "维修"});

        JPanel p = new JPanel(new GridLayout(0, 2, 6, 6));
        p.add(new JLabel("床位号:")); p.add(bedNo);
        p.add(new JLabel("状态:")); p.add(status);

        int ok = JOptionPane.showConfirmDialog(this, p, "新增床位", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;

        try {
            Bed b = new Bed();
            b.setRoomId(roomId);
            b.setBedNo(bedNo.getText().trim());
            b.setStatus((String) status.getSelectedItem());
            bedDao.insert(b);
            refreshBeds();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "新增床位失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }
}
