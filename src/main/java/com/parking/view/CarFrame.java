package com.parking.view;

import com.parking.dao.CarDao;
import com.parking.entity.Car;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class CarFrame extends JFrame {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    private CarDao carDao = new CarDao();

    public CarFrame() {

        setTitle("车辆信息管理");
        setSize(1000, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 20, 20)
        );

        // 页面标题
        JLabel titleLabel = new JLabel("车辆信息管理");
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
        JButton addButton = new JButton("添加车辆");
        JButton updateButton = new JButton("修改车辆");
        JButton deleteButton = new JButton("删除车辆");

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

        searchPanel.add(new JLabel("车牌/车主/车型："));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        opPanel.add(addButton);
        opPanel.add(updateButton);
        opPanel.add(deleteButton);

        // 车辆信息表格
        String[] columns = {
                "车牌号码", "车辆类型", "车辆颜色", "车主编号", "车主姓名"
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
        searchButton.addActionListener(e -> searchCars());

        refreshButton.addActionListener(e -> loadCars());

        addButton.addActionListener(e -> addCar());

        updateButton.addActionListener(e -> updateCar());

        deleteButton.addActionListener(e -> deleteCar());

        // 初始加载数据
        loadCars();
    }

    // 加载全部车辆
    private void loadCars() {

        List<Car> cars = carDao.getAllCars();

        showCars(cars);
    }

    // 显示车辆数据
    private void showCars(List<Car> cars) {

        tableModel.setRowCount(0);

        for (Car c : cars) {

            Object[] row = {
                    c.getPlateNo(),
                    c.getCarType(),
                    c.getCarColor(),
                    c.getOwnerId(),
                    c.getOwnerName()
            };

            tableModel.addRow(row);
        }
    }

    // 条件查询
    private void searchCars() {

        String keyword = searchField.getText().trim();

        List<Car> cars = carDao.searchCars(keyword);

        showCars(cars);
    }

    // 添加车辆
    private void addCar() {

        CarDialog dialog = new CarDialog(this, null);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            Car car = dialog.getCar();

            if (carDao.addCar(car)) {
                JOptionPane.showMessageDialog(this, "添加成功！");
                loadCars();
            } else {
                JOptionPane.showMessageDialog(this, "添加失败，请检查车牌号码是否重复！");
            }
        }
    }

    // 修改车辆
    private void updateCar() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一辆车！");
            return;
        }

        Car oldCar = new Car(
                tableModel.getValueAt(row, 0).toString(),
                tableModel.getValueAt(row, 1) == null ? null :
                        tableModel.getValueAt(row, 1).toString(),
                tableModel.getValueAt(row, 2) == null ? null :
                        tableModel.getValueAt(row, 2).toString(),
                tableModel.getValueAt(row, 3).toString(),
                tableModel.getValueAt(row, 4) == null ? null :
                        tableModel.getValueAt(row, 4).toString()
        );

        CarDialog dialog = new CarDialog(this, oldCar);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            Car car = dialog.getCar();

            if (carDao.updateCar(car)) {
                JOptionPane.showMessageDialog(this, "修改成功！");
                loadCars();
            } else {
                JOptionPane.showMessageDialog(this, "修改失败！");
            }
        }
    }

    // 删除车辆
    private void deleteCar() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一辆车！");
            return;
        }

        String plateNo = tableModel.getValueAt(row, 0).toString();

        int result = JOptionPane.showConfirmDialog(
                this,
                "确定删除车牌号码为 " + plateNo + " 的车辆吗？",
                "删除确认",
                JOptionPane.YES_NO_OPTION
        );

        if (result == JOptionPane.YES_OPTION) {

            boolean success = carDao.deleteCar(plateNo);

            if (success) {
                JOptionPane.showMessageDialog(this, "删除成功！");
                loadCars();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "删除失败！这辆车已有进出记录，请先删除对应的停车记录。"
                );
            }
        }
    }
}
