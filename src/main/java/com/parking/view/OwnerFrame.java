package com.parking.view;

import com.parking.dao.OwnerDao;
import com.parking.entity.Owner;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class OwnerFrame extends JFrame {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    private OwnerDao ownerDao = new OwnerDao();

    public OwnerFrame() {

        setTitle("车主信息管理");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 20, 20)
        );

        // 页面标题
        JLabel titleLabel = new JLabel("车主信息管理");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        titleLabel.setForeground(new Color(43, 87, 154));

        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // 查询条件区域（第一行）
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        searchPanel.setBackground(Color.WHITE);

        // 操作按钮区域（第二行，避免按钮过多被挤掉）
        JPanel opPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        opPanel.setBackground(Color.WHITE);

        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(
                BorderFactory.createEmptyBorder(5, 0, 10, 0)
        );

        topPanel.add(searchPanel);
        topPanel.add(opPanel);

        searchField = new JTextField(18);
        searchField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        searchField.setPreferredSize(new Dimension(180, 35));

        JButton searchButton = new JButton("查询");
        JButton refreshButton = new JButton("刷新");
        JButton addButton = new JButton("添加车主");
        JButton updateButton = new JButton("修改车主");
        JButton deleteButton = new JButton("删除车主");

        // 统一设置按钮样式
        JButton[] buttons = {
                searchButton, refreshButton,
                addButton, updateButton, deleteButton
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

        addButton.setBackground(new Color(46, 125, 90));
        addButton.setForeground(Color.WHITE);

        updateButton.setBackground(new Color(230, 155, 55));
        updateButton.setForeground(Color.WHITE);

        deleteButton.setBackground(new Color(190, 65, 65));
        deleteButton.setForeground(Color.WHITE);

        searchPanel.add(new JLabel("车主编号/姓名："));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        opPanel.add(addButton);
        opPanel.add(updateButton);
        opPanel.add(deleteButton);

        // 车主信息表格
        String[] columns = {
                "车主编号", "车主姓名", "联系电话", "联系地址"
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

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(topPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);

        // 按钮事件
        searchButton.addActionListener(e -> searchOwners());

        refreshButton.addActionListener(e -> loadOwners());

        addButton.addActionListener(e -> addOwner());

        updateButton.addActionListener(e -> updateOwner());

        deleteButton.addActionListener(e -> deleteOwner());

        // 初始加载数据
        loadOwners();
    }

    // 加载全部车主
    private void loadOwners() {

        List<Owner> owners = ownerDao.getAllOwners();

        showOwners(owners);
    }

    // 显示车主数据
    private void showOwners(List<Owner> owners) {

        tableModel.setRowCount(0);

        for (Owner o : owners) {

            Object[] row = {
                    o.getOwnerId(),
                    o.getOwnerName(),
                    o.getPhone(),
                    o.getAddress()
            };

            tableModel.addRow(row);
        }
    }

    // 条件查询
    private void searchOwners() {

        String keyword = searchField.getText().trim();

        List<Owner> owners = ownerDao.searchOwners(keyword);

        showOwners(owners);
    }

    // 添加车主
    private void addOwner() {

        OwnerDialog dialog = new OwnerDialog(this, null);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            Owner owner = dialog.getOwnerData();

            if (ownerDao.addOwner(owner)) {
                JOptionPane.showMessageDialog(this, "添加成功！");
                loadOwners();
            } else {
                JOptionPane.showMessageDialog(this, "添加失败，请检查车主编号是否重复！");
            }
        }
    }

    // 修改车主
    private void updateOwner() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一名车主！");
            return;
        }

        Owner oldOwner = new Owner(
                tableModel.getValueAt(row, 0).toString(),
                tableModel.getValueAt(row, 1).toString(),
                tableModel.getValueAt(row, 2) == null ? null :
                        tableModel.getValueAt(row, 2).toString(),
                tableModel.getValueAt(row, 3) == null ? null :
                        tableModel.getValueAt(row, 3).toString()
        );

        OwnerDialog dialog = new OwnerDialog(this, oldOwner);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            Owner owner = dialog.getOwnerData();

            if (ownerDao.updateOwner(owner)) {
                JOptionPane.showMessageDialog(this, "修改成功！");
                loadOwners();
            } else {
                JOptionPane.showMessageDialog(this, "修改失败！");
            }
        }
    }

    // 删除车主
    private void deleteOwner() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一名车主！");
            return;
        }

        String ownerId = tableModel.getValueAt(row, 0).toString();

        int result = JOptionPane.showConfirmDialog(
                this,
                "确定删除车主编号为 " + ownerId + " 的车主吗？",
                "删除确认",
                JOptionPane.YES_NO_OPTION
        );

        if (result == JOptionPane.YES_OPTION) {

            boolean success = ownerDao.deleteOwner(ownerId);

            if (success) {
                JOptionPane.showMessageDialog(this, "删除成功！");
                loadOwners();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "删除失败！该车主名下还有车辆，请先删除他的车辆信息。"
                );
            }
        }
    }
}
