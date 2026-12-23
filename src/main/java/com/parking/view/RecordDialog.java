package com.parking.view;

import com.parking.dao.CarDao;
import com.parking.dao.ParkingRecordDao;

import javax.swing.*;
import java.awt.*;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.List;

public class RecordDialog extends JDialog {

    private JComboBox<String> plateNoBox;
    private JTextField inTimeField;

    private Runnable refreshCallback;

    private CarDao carDao = new CarDao();
    private ParkingRecordDao recordDao = new ParkingRecordDao();

    private SimpleDateFormat format =
            new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public RecordDialog(JFrame parent, Runnable refreshCallback) {
        super(parent, "进场登记", true);

        this.refreshCallback = refreshCallback;

        setSize(450, 260);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 8, 12, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 标题
        JLabel titleLabel = new JLabel("车辆进场登记");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setForeground(new Color(43, 87, 154));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);

        // 车牌号码（下拉框，只能选择已有车辆）
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("车牌号码："), gbc);

        plateNoBox = new JComboBox<>();

        List<String> plateNos = carDao.getAllPlateNos();

        for (String plateNo : plateNos) {
            plateNoBox.addItem(plateNo);
        }

        gbc.gridx = 1;
        mainPanel.add(plateNoBox, gbc);

        // 进场时间
        gbc.gridy = 2;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("进场时间："), gbc);

        inTimeField = new JTextField(18);
        inTimeField.setText(format.format(new Timestamp(System.currentTimeMillis())));

        gbc.gridx = 1;
        mainPanel.add(inTimeField, gbc);

        // 按钮区域
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);

        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        mainPanel.add(buttonPanel, gbc);

        cancelButton.addActionListener(e -> dispose());

        // 保存进场记录
        saveButton.addActionListener(e -> {

            if (plateNoBox.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(
                        this, "请先在【车辆信息管理】中添加车辆！"
                );
                return;
            }

            String plateNo = plateNoBox.getSelectedItem().toString();
            String timeText = inTimeField.getText().trim();

            if (timeText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请填写进场时间！");
                return;
            }

            Timestamp inTime;

            try {
                format.setLenient(false);
                inTime = new Timestamp(format.parse(timeText).getTime());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "进场时间格式不对，正确格式：2026-12-21 08:30:00"
                );
                return;
            }

            // 检查车辆是否已经在场内
            if (isCarInParking(plateNo)) {
                JOptionPane.showMessageDialog(
                        this,
                        "该车辆当前仍在场内，请先办理出场登记！"
                );
                return;
            }

            boolean success = recordDao.addRecord(plateNo, inTime);

            if (success) {
                JOptionPane.showMessageDialog(this, "进场登记成功！");
                dispose();

                // 通知记录管理界面刷新数据
                if (refreshCallback != null) {
                    refreshCallback.run();
                }
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "进场登记失败！请检查车牌号码是否正确。"
                );
            }
        });

        add(mainPanel);
    }

    // 判断这辆车是否还在场内
    private boolean isCarInParking(String plateNo) {

        List<com.parking.entity.ParkingRecord> records = recordDao.getAllRecords();

        for (com.parking.entity.ParkingRecord record : records) {
            if (record.getPlateNo().equals(plateNo) && record.getOutTime() == null) {
                return true;
            }
        }

        return false;
    }
}
