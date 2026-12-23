package com.parking.view;

import com.parking.entity.Owner;

import javax.swing.*;
import java.awt.*;

public class OwnerDialog extends JDialog {

    private JTextField ownerIdField;
    private JTextField ownerNameField;
    private JTextField phoneField;
    private JTextField addressField;

    private Owner owner;
    private boolean confirmed = false;

    public OwnerDialog(JFrame ownerFrame, Owner owner) {
        super(ownerFrame, true);

        this.owner = owner;

        setTitle(owner == null ? "添加车主" : "修改车主信息");
        setSize(420, 320);
        setLocationRelativeTo(ownerFrame);
        setResizable(false);

        initComponents();
    }

    private void initComponents() {

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 15, 25));

        ownerIdField = new JTextField();
        ownerNameField = new JTextField();
        phoneField = new JTextField();
        addressField = new JTextField();

        panel.add(new JLabel("车主编号："));
        panel.add(ownerIdField);

        panel.add(new JLabel("车主姓名："));
        panel.add(ownerNameField);

        panel.add(new JLabel("联系电话："));
        panel.add(phoneField);

        panel.add(new JLabel("联系地址："));
        panel.add(addressField);

        add(panel, BorderLayout.CENTER);

        JButton confirmButton = new JButton("确定");
        JButton cancelButton = new JButton("取消");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);

        add(buttonPanel, BorderLayout.SOUTH);

        confirmButton.addActionListener(e -> confirm());
        cancelButton.addActionListener(e -> dispose());

        // 修改模式下，自动填入原有车主信息
        if (owner != null) {
            ownerIdField.setText(owner.getOwnerId());
            ownerNameField.setText(owner.getOwnerName());
            phoneField.setText(owner.getPhone());
            addressField.setText(owner.getAddress());

            // 修改时不允许改变车主编号
            ownerIdField.setEditable(false);
        }
    }

    private void confirm() {

        String ownerId = ownerIdField.getText().trim();
        String ownerName = ownerNameField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();

        if (ownerId.isEmpty() || ownerName.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "车主编号和车主姓名不能为空！"
            );
            return;
        }

        // 联系电话校验：允许为空，不为空时必须是11位数字
        if (!phone.isEmpty() && !phone.matches("\\d{11}")) {
            JOptionPane.showMessageDialog(
                    this, "联系电话请输入11位数字！"
            );
            return;
        }

        owner = new Owner(ownerId, ownerName, phone, address);

        confirmed = true;
        dispose();
    }

    // 注意：JDialog 本身已有 getOwner() 方法（返回父窗口），
    // 所以这里的方法名用 getOwnerData()，避免方法冲突
    public Owner getOwnerData() {
        return owner;
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}
