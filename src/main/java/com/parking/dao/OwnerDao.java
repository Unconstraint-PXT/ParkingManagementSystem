package com.parking.dao;

import com.parking.entity.Owner;
import com.parking.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OwnerDao {

    // 查询全部车主信息
    public List<Owner> getAllOwners() {

        List<Owner> owners = new ArrayList<>();

        String sql = "SELECT 车主编号, 车主姓名, 联系电话, 联系地址 FROM 车主信息";

        try (
                Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()
        ) {

            while (rs.next()) {

                Owner owner = new Owner();

                owner.setOwnerId(rs.getString("车主编号"));
                owner.setOwnerName(rs.getString("车主姓名"));
                owner.setPhone(rs.getString("联系电话"));
                owner.setAddress(rs.getString("联系地址"));

                owners.add(owner);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return owners;
    }

    // 添加车主
    public boolean addOwner(Owner owner) {

        String sql = "INSERT INTO 车主信息 (车主编号, 车主姓名, 联系电话, 联系地址) "
                + "VALUES (?, ?, ?, ?)";

        try (
                Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {

            pstmt.setString(1, owner.getOwnerId());
            pstmt.setString(2, owner.getOwnerName());
            pstmt.setString(3, owner.getPhone());
            pstmt.setString(4, owner.getAddress());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 修改车主（车主编号不可修改，用它定位记录）
    public boolean updateOwner(Owner owner) {

        String sql = "UPDATE 车主信息 SET 车主姓名=?, 联系电话=?, 联系地址=? "
                + "WHERE 车主编号=?";

        try (
                Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {

            pstmt.setString(1, owner.getOwnerName());
            pstmt.setString(2, owner.getPhone());
            pstmt.setString(3, owner.getAddress());
            pstmt.setString(4, owner.getOwnerId());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 删除车主
    public boolean deleteOwner(String ownerId) {

        String sql = "DELETE FROM 车主信息 WHERE 车主编号=?";

        try (
                Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {

            pstmt.setString(1, ownerId);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 按车主编号或姓名模糊查询
    public List<Owner> searchOwners(String keyword) {

        List<Owner> owners = new ArrayList<>();

        String sql = "SELECT 车主编号, 车主姓名, 联系电话, 联系地址 FROM 车主信息 "
                + "WHERE 车主编号 LIKE ? OR 车主姓名 LIKE ?";

        try (
                Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {

            pstmt.setString(1, "%" + keyword + "%");
            pstmt.setString(2, "%" + keyword + "%");

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {

                    Owner owner = new Owner();

                    owner.setOwnerId(rs.getString("车主编号"));
                    owner.setOwnerName(rs.getString("车主姓名"));
                    owner.setPhone(rs.getString("联系电话"));
                    owner.setAddress(rs.getString("联系地址"));

                    owners.add(owner);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return owners;
    }
}
