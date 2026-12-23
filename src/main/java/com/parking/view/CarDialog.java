package com.parking.view;

import com.parking.dao.OwnerDao;
import com.parking.entity.Car;
import com.parking.entity.Owner;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class CarDialog extends JDialog {

    private JTextField plateNoField;
    private JComboBox<String> carTypeBox;
    private JComboBox<String> carColorBox;
    private JComboBox<String> ownerBox;

    private Car car;
    private boolean confirmed = false;

    private OwnerDao ownerDao = new OwnerDao();

    public CarDialog(JFrame ownerFrame, Car car) {
        super(ownerFrame, true);

        this.car = car;

        setTitle(car == null ? "添加车辆" : "修改车辆信息");
        setSize(420, 320);
        setLocationRelativeTo(ownerFrame);
        setResizable(false);

        initComponents();
    }

    private void initComponents() {

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 15, 25));

        plateNoField = new JTextField();

        carTypeBox = new JComboBox<>(new String[]{
                "轿车", "SUV", "商务车", "货车", "新能源"
        });

        carColorBox = new JComboBox<>(new String[]{
                "白色", "黑色", "灰色", "红色", "蓝色", "银色"
        });

        // 车主下拉框：直接显示 "O001 - 张三"
        ownerBox = new JComboBox<>();

        List<Owner> owners = ownerDao.getAllOwners();

        for (Owner owner : owners) {
            ownerBox.addItem(owner.toString());
        }

        panel.add(new JLabel("车牌号码："));
        panel.add(plateNoField);

        panel.add(new JLabel("车辆类型："));
        panel.add(carTypeBox);

        panel.add(new JLabel("车辆颜色："));
        panel.add(carColorBox);

        panel.add(new JLabel("所属车主："));
        panel.add(ownerBox);

        add(panel, BorderLayout.CENTER);

        JButton confirmButton = new JButton("确定");
        JButton cancelButton = new JButton("取消");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);

        add(buttonPanel, BorderLayout.SOUTH);

        confirmButton.addActionListener(e -> confirm());
        cancelButton.addActionListener(e -> dispose());

        // 修改模式下，自动填入原有车辆信息
        if (car != null) {
            plateNoField.setText(car.getPlateNo());
            carTypeBox.setSelectedItem(car.getCarType());
            carColorBox.setSelectedItem(car.getCarColor());

            if (car.getOwnerId() != null) {
                for (int i = 0; i < ownerBox.getItemCount(); i++) {
                    String item = ownerBox.getItemAt(i);
                    if (item.startsWith(car.getOwnerId() + " -")) {
                        ownerBox.setSelectedIndex(i);
                        break;
                    }
                }
            }

            // 修改时不允许改变车牌号码
            plateNoField.setEditable(false);
        }
    }

    private void confirm() {

        String plateNo = plateNoField.getText().trim().toUpperCase();
        String carType = (String) carTypeBox.getSelectedItem();
        String carColor = (String) carColorBox.getSelectedItem();

        if (plateNo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "车牌号码不能为空！");
            return;
        }

        if (ownerBox.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(
                    this, "请先在【车主信息管理】中添加车主！"
            );
            return;
        }

        // 从 "O001 - 张三" 中取出车主编号
        String selected = ownerBox.getSelectedItem().toString();
        String ownerId = selected.split(" - ")[0].trim();

        car = new Car(plateNo, carType, carColor, ownerId, null);

        confirmed = true;
        dispose();
    }

    public Car getCar() {
        return car;
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}
