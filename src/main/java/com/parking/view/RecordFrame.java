package com.parking.view;

import com.parking.dao.ParkingRecordDao;
import com.parking.entity.ParkingRecord;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class RecordFrame extends JFrame {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JTextField dateField;
    private JLabel statusLabel;

    private ParkingRecordDao recordDao = new ParkingRecordDao();

    private SimpleDateFormat format =
            new SimpleDateFormat("yyyy-MM-dd HH:mm");

    public RecordFrame() {

        setTitle("车辆进出记录管理");
        setSize(1100, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        );

        // 页面标题
        JLabel titleLabel = new JLabel("车辆进出记录管理");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        titleLabel.setForeground(new Color(43, 87, 154));

        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // 查询区域
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        searchPanel.setBackground(Color.WHITE);

        searchField = new JTextField(14);
        searchField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        searchField.setPreferredSize(new Dimension(140, 35));

        dateField = new JTextField(10);
        dateField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        dateField.setPreferredSize(new Dimension(120, 35));

        JButton searchButton = new JButton("查询");
        JButton refreshButton = new JButton("刷新");
        JButton inButton = new JButton("进场登记");
        JButton outButton = new JButton("出场登记");
        JButton deleteButton = new JButton("删除记录");

        // 统一设置按钮样式
        JButton[] buttons = {
                searchButton, refreshButton,
                inButton, outButton, deleteButton
        };

        for (JButton button : buttons) {
            button.setFont(new Font("微软雅黑", Font.PLAIN, 13));
            button.setPreferredSize(new Dimension(95, 35));
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        searchButton.setBackground(new Color(43, 87, 154));
        searchButton.setForeground(Color.WHITE);

        refreshButton.setBackground(new Color(230, 235, 242));
        refreshButton.setForeground(new Color(60, 70, 85));

        inButton.setBackground(new Color(46, 125, 90));
        inButton.setForeground(Color.WHITE);

        outButton.setBackground(new Color(230, 155, 55));
        outButton.setForeground(Color.WHITE);

        deleteButton.setBackground(new Color(190, 65, 65));
        deleteButton.setForeground(Color.WHITE);

        searchPanel.add(new JLabel("车牌/车主："));
        searchPanel.add(searchField);
        searchPanel.add(new JLabel("进场日期："));
        searchPanel.add(dateField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);
        searchPanel.add(inButton);
        searchPanel.add(outButton);
        searchPanel.add(deleteButton);

        // 提示文字
        JLabel tipLabel = new JLabel(
                "日期格式：2026-12-21，留空表示不按日期筛选"
        );
        tipLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        tipLabel.setForeground(new Color(140, 150, 165));

        JPanel topWrapper = new JPanel(new BorderLayout());
        topWrapper.setBackground(Color.WHITE);
        topWrapper.add(searchPanel, BorderLayout.NORTH);
        topWrapper.add(tipLabel, BorderLayout.SOUTH);

        // 记录表格
        String[] columns = {
                "记录ID", "车牌号码", "车主姓名", "车辆类型",
                "进场时间", "出场时间", "停车时长(分钟)", "停放状态"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);

        // 表格基本样式
        table.setRowHeight(35);
        table.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        table.setSelectionBackground(new Color(210, 225, 245));
        table.setSelectionForeground(new Color(35, 65, 110));
        table.setGridColor(new Color(230, 235, 242));
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);

        // 表头样式
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("微软雅黑", Font.BOLD, 14));
        header.setBackground(new Color(43, 87, 154));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 40));

        // 表格滚动区域
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Color.WHITE);

        // 底部车位统计
        statusLabel = new JLabel("车位统计加载中...");
        statusLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        statusLabel.setForeground(new Color(46, 125, 90));
        statusLabel.setBorder(
                BorderFactory.createEmptyBorder(8, 5, 0, 5)
        );

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(topWrapper, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        centerPanel.add(statusLabel, BorderLayout.SOUTH);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);

        // 按钮事件
        searchButton.addActionListener(e -> searchRecords());

        refreshButton.addActionListener(e -> loadRecords());

        inButton.addActionListener(e ->
                new RecordDialog(this, () -> {
                    loadRecords();
                    updateStatusBar();
                }).setVisible(true)
        );

        outButton.addActionListener(e -> checkOut());

        deleteButton.addActionListener(e -> deleteRecord());

        // 初始加载数据
        loadRecords();
    }

    // 加载全部进出记录
    private void loadRecords() {

        List<ParkingRecord> records = recordDao.getAllRecords();

        showRecords(records);

        updateStatusBar();
    }

    // 显示记录数据
    private void showRecords(List<ParkingRecord> records) {

        tableModel.setRowCount(0);

        for (ParkingRecord r : records) {

            Object[] row = {
                    r.getRecId(),
                    r.getPlateNo(),
                    r.getOwnerName(),
                    r.getCarType(),
                    r.getInTime() == null ? "—" : format.format(r.getInTime()),
                    r.getOutTime() == null ? "—" : format.format(r.getOutTime()),
                    r.getDuration() == null ? "—" : r.getDuration(),
                    r.getStatus() == null ? "停放中" : r.getStatus()
            };

            tableModel.addRow(row);
        }
    }

    // 更新底部车位统计
    private void updateStatusBar() {

        int total = recordDao.getTotalSpace();
        int in = recordDao.getInCount();
        int remain = recordDao.getRemainSpace();

        statusLabel.setText(
                "总车位数：" + total
                        + "    当前在场车辆：" + in
                        + "    剩余车位：" + remain
        );
    }

    // 条件查询：车牌号码（或车主姓名）+ 进场日期
    private void searchRecords() {

        String keyword = searchField.getText().trim();
        String date = dateField.getText().trim();

        // 日期格式检查
        if (!date.isEmpty() && !date.matches("\\d{4}-\\d{2}-\\d{2}")) {
            JOptionPane.showMessageDialog(
                    this, "日期格式不对，正确格式：2026-12-21"
            );
            return;
        }

        List<ParkingRecord> records = recordDao.searchRecords(keyword, date);

        showRecords(records);
    }

    // 出场登记
    private void checkOut() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一条停车记录！");
            return;
        }

        String status = tableModel.getValueAt(row, 7).toString();

        if ("已离场".equals(status)) {
            JOptionPane.showMessageDialog(
                    this, "这辆车已经出场，不需要重复登记！"
            );
            return;
        }

        int recId = Integer.parseInt(
                tableModel.getValueAt(row, 0).toString()
        );

        String plateNo = tableModel.getValueAt(row, 1).toString();

        int result = JOptionPane.showConfirmDialog(
                this,
                "确定为车牌 " + plateNo + " 的车辆办理出场吗？",
                "出场确认",
                JOptionPane.YES_NO_OPTION
        );

        if (result != JOptionPane.YES_OPTION) {
            return;
        }

        boolean success = recordDao.checkOut(recId);

        if (success) {
            JOptionPane.showMessageDialog(
                    this, "出场登记成功！停车时长和停放状态已自动计算。"
            );
            loadRecords();
        } else {
            JOptionPane.showMessageDialog(this, "出场登记失败！");
        }
    }

    // 删除记录
    private void deleteRecord() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一条停车记录！");
            return;
        }

        int recId = Integer.parseInt(
                tableModel.getValueAt(row, 0).toString()
        );

        int result = JOptionPane.showConfirmDialog(
                this,
                "确定删除记录ID为 " + recId + " 的停车记录吗？",
                "删除确认",
                JOptionPane.YES_NO_OPTION
        );

        if (result == JOptionPane.YES_OPTION) {

            boolean success = recordDao.deleteRecord(recId);

            if (success) {
                JOptionPane.showMessageDialog(this, "删除成功！");
                loadRecords();
            } else {
                JOptionPane.showMessageDialog(this, "删除失败！");
            }
        }
    }
}
