package com.parking.view;

import com.parking.util.DBUtil;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {

        // 设置窗口标题
        setTitle("停车场车辆管理系统 - 用户登录");

        // 设置窗口大小
        setSize(450, 330);

        // 窗口居中
        setLocationRelativeTo(null);

        // 关闭窗口时退出程序
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 创建主面板
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(new Color(245, 248, 252));

        // 系统标题
        JLabel titleLabel = new JLabel("停车场车辆管理系统");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 25));
        titleLabel.setBounds(75, 35, 300, 40);
        panel.add(titleLabel);

        // 用户名标签
        JLabel usernameLabel = new JLabel("用户名：");
        usernameLabel.setFont(new Font("微软雅黑", Font.PLAIN, 15));
        usernameLabel.setBounds(75, 110, 80, 30);
        panel.add(usernameLabel);

        // 用户名输入框
        usernameField = new JTextField();
        usernameField.setBounds(155, 110, 210, 32);
        panel.add(usernameField);

        // 密码标签
        JLabel passwordLabel = new JLabel("密  码：");
        passwordLabel.setFont(new Font("微软雅黑", Font.PLAIN, 15));
        passwordLabel.setBounds(75, 160, 80, 30);
        panel.add(passwordLabel);

        // 密码输入框
        passwordField = new JPasswordField();
        passwordField.setBounds(155, 160, 210, 32);
        panel.add(passwordField);

        // 登录按钮
        JButton loginButton = new JButton("登 录");
        loginButton.setFont(new Font("微软雅黑", Font.BOLD, 16));
        loginButton.setBounds(155, 220, 210, 38);
        panel.add(loginButton);

        // 点击登录按钮
        loginButton.addActionListener(e -> login());

        // 回车登录
        passwordField.addActionListener(e -> login());

        add(panel);
    }

    // 登录验证
    private void login() {

        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "用户名和密码不能为空！");
            return;
        }

        String sql = "SELECT * FROM 系统用户 WHERE 用户名=? AND 密码=?";

        try (
                Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {

                    JOptionPane.showMessageDialog(this, "登录成功！");

                    // 进入系统主界面
                    new MainFrame().setVisible(true);

                    // 关闭登录窗口
                    dispose();

                } else {

                    JOptionPane.showMessageDialog(this, "用户名或密码错误！");
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "数据库连接失败：" + e.getMessage()
            );

            e.printStackTrace();
        }
    }
}
