package com.parking.view;

import com.parking.dao.ParkingRecordDao;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private JLabel totalLabel;
    private JLabel inLabel;
    private JLabel remainLabel;

    private ParkingRecordDao recordDao = new ParkingRecordDao();

    public MainFrame() {

        setTitle("停车场车辆管理系统");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout());

        // 顶部标题栏
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(35, 65, 110));
        headerPanel.setPreferredSize(new Dimension(1100, 85));

        // 左侧标题区域
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(new Color(35, 65, 110));
        titlePanel.setBorder(
                BorderFactory.createEmptyBorder(12, 25, 10, 10)
        );

        JLabel titleLabel = new JLabel("停车场车辆管理系统");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 23));
        titleLabel.setForeground(Color.WHITE);

        JLabel subTitleLabel = new JLabel("Parking Management System");
        subTitleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        subTitleLabel.setForeground(new Color(210, 220, 235));

        titlePanel.add(titleLabel);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subTitleLabel);

        // 右侧版本信息
        JLabel versionLabel = new JLabel("管理平台  |  V1.0");
        versionLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        versionLabel.setForeground(new Color(220, 230, 245));
        versionLabel.setBorder(
                BorderFactory.createEmptyBorder(0, 0, 0, 25)
        );

        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(versionLabel, BorderLayout.EAST);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // 左侧菜单
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setPreferredSize(new Dimension(190, 0));
        leftPanel.setBackground(new Color(238, 242, 247));
        leftPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 12, 15, 12)
        );

        // 菜单标题
        JLabel menuTitle = new JLabel("功能导航");
        menuTitle.setFont(new Font("微软雅黑", Font.BOLD, 16));
        menuTitle.setForeground(new Color(70, 85, 105));
        menuTitle.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 20, 10)
        );

        leftPanel.add(menuTitle, BorderLayout.NORTH);

        // 功能按钮区域
        JPanel menuPanel = new JPanel(new GridLayout(3, 1, 0, 12));
        menuPanel.setBackground(new Color(238, 242, 247));

        JButton ownerButton = new JButton("车主信息管理");
        JButton carButton = new JButton("车辆信息管理");
        JButton recordButton = new JButton("进出记录管理");

        JButton[] menuButtons = {ownerButton, carButton, recordButton};

        for (JButton button : menuButtons) {
            button.setFont(new Font("微软雅黑", Font.BOLD, 14));
            button.setForeground(Color.WHITE);
            button.setBackground(new Color(43, 87, 154));
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setPreferredSize(new Dimension(160, 45));
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            menuPanel.add(button);
        }

        leftPanel.add(menuPanel, BorderLayout.CENTER);

        // 底部退出按钮
        JButton exitButton = new JButton("退出系统");
        exitButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        exitButton.setForeground(new Color(80, 80, 80));
        exitButton.setBackground(new Color(225, 230, 237));
        exitButton.setFocusPainted(false);
        exitButton.setBorderPainted(false);
        exitButton.setPreferredSize(new Dimension(160, 42));

        leftPanel.add(exitButton, BorderLayout.SOUTH);

        mainPanel.add(leftPanel, BorderLayout.WEST);

        // 右侧内容区域
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        // 欢迎文字
        JLabel welcomeLabel = new JLabel("欢迎使用停车场车辆管理系统，请从左侧选择要管理的模块。");
        welcomeLabel.setFont(new Font("微软雅黑", Font.BOLD, 17));
        welcomeLabel.setForeground(new Color(43, 87, 154));
        welcomeLabel.setBorder(
                BorderFactory.createEmptyBorder(10, 0, 20, 0)
        );

        // 车位统计区域
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        statsPanel.setBackground(Color.WHITE);

        totalLabel = new JLabel("0", SwingConstants.CENTER);
        inLabel = new JLabel("0", SwingConstants.CENTER);
        remainLabel = new JLabel("0", SwingConstants.CENTER);

        statsPanel.add(createStatCard("总车位数", totalLabel, new Color(43, 87, 154)));
        statsPanel.add(createStatCard("当前在场车辆", inLabel, new Color(230, 155, 55)));
        statsPanel.add(createStatCard("剩余车位", remainLabel, new Color(46, 125, 90)));

        // 统计区域下方的说明和刷新按钮
        JPanel statsWrapper = new JPanel(new BorderLayout());
        statsWrapper.setBackground(Color.WHITE);
        statsWrapper.add(statsPanel, BorderLayout.CENTER);

        JPanel refreshPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        refreshPanel.setBackground(Color.WHITE);

        JButton refreshButton = new JButton("刷新车位统计");
        refreshButton.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        refreshButton.setPreferredSize(new Dimension(130, 34));
        refreshButton.setFocusPainted(false);
        refreshButton.setBorderPainted(false);
        refreshButton.setBackground(new Color(230, 235, 242));
        refreshButton.setForeground(new Color(60, 70, 85));
        refreshButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        refreshPanel.add(refreshButton);
        statsWrapper.add(refreshPanel, BorderLayout.SOUTH);

        contentPanel.add(welcomeLabel, BorderLayout.NORTH);
        contentPanel.add(statsWrapper, BorderLayout.CENTER);

        mainPanel.add(contentPanel, BorderLayout.CENTER);

        add(mainPanel);

        // 按钮事件：打开各个管理窗口
        ownerButton.addActionListener(e -> new OwnerFrame().setVisible(true));

        carButton.addActionListener(e -> new CarFrame().setVisible(true));

        recordButton.addActionListener(e -> new RecordFrame().setVisible(true));

        refreshButton.addActionListener(e -> loadStats());

        exitButton.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(
                    this,
                    "确定退出系统吗？",
                    "退出确认",
                    JOptionPane.YES_NO_OPTION
            );

            if (result == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });

        // 初始加载车位统计
        loadStats();
    }

    // 创建一个统计卡片
    private JPanel createStatCard(String title, JLabel valueLabel, Color color) {

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(
                BorderFactory.createEmptyBorder(25, 20, 25, 20)
        );

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 15));
        titleLabel.setForeground(new Color(235, 240, 248));

        valueLabel.setFont(new Font("微软雅黑", Font.BOLD, 42));
        valueLabel.setForeground(Color.WHITE);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    // 加载车位统计信息
    private void loadStats() {

        totalLabel.setText(String.valueOf(recordDao.getTotalSpace()));
        inLabel.setText(String.valueOf(recordDao.getInCount()));
        remainLabel.setText(String.valueOf(recordDao.getRemainSpace()));
    }
}
