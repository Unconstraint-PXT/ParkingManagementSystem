package com.parking.dao;

import com.parking.entity.Car;
import com.parking.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CarDao {

    // 查询全部车辆信息（带车主姓名）
    public List<Car> getAllCars() {

        List<Car> cars = new ArrayList<>();

        String sql = "SELECT c.车牌号码, c.车辆类型, c.车辆颜色, c.车主编号, o.车主姓名 "
                + "FROM 车辆信息 c "
                + "INNER JOIN 车主信息 o ON c.车主编号 = o.车主编号 "
                + "ORDER BY c.车牌号码";

        try (
                Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()
        ) {

            while (rs.next()) {

                Car car = new Car();

                car.setPlateNo(rs.getString("车牌号码"));
                car.setCarType(rs.getString("车辆类型"));
                car.setCarColor(rs.getString("车辆颜色"));
                car.setOwnerId(rs.getString("车主编号"));
                car.setOwnerName(rs.getString("车主姓名"));

                cars.add(car);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return cars;
    }

    // 添加车辆
    public boolean addCar(Car car) {

        String sql = "INSERT INTO 车辆信息 (车牌号码, 车辆类型, 车辆颜色, 车主编号) "
                + "VALUES (?, ?, ?, ?)";

        try (
                Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {

            pstmt.setString(1, car.getPlateNo());
            pstmt.setString(2, car.getCarType());
            pstmt.setString(3, car.getCarColor());
            pstmt.setString(4, car.getOwnerId());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 修改车辆（车牌号码不可修改，用它定位记录）
    public boolean updateCar(Car car) {

        String sql = "UPDATE 车辆信息 SET 车辆类型=?, 车辆颜色=?, 车主编号=? "
                + "WHERE 车牌号码=?";

        try (
                Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {

            pstmt.setString(1, car.getCarType());
            pstmt.setString(2, car.getCarColor());
            pstmt.setString(3, car.getOwnerId());
            pstmt.setString(4, car.getPlateNo());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 删除车辆
    public boolean deleteCar(String plateNo) {

        String sql = "DELETE FROM 车辆信息 WHERE 车牌号码=?";

        try (
                Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {

            pstmt.setString(1, plateNo);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 按车牌号码、车主姓名、车辆类型模糊查询
    public List<Car> searchCars(String keyword) {

        List<Car> cars = new ArrayList<>();

        String sql = "SELECT c.车牌号码, c.车辆类型, c.车辆颜色, c.车主编号, o.车主姓名 "
                + "FROM 车辆信息 c "
                + "INNER JOIN 车主信息 o ON c.车主编号 = o.车主编号 "
                + "WHERE c.车牌号码 LIKE ? OR o.车主姓名 LIKE ? OR c.车辆类型 LIKE ? "
                + "ORDER BY c.车牌号码";

        try (
                Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {

            pstmt.setString(1, "%" + keyword + "%");
            pstmt.setString(2, "%" + keyword + "%");
            pstmt.setString(3, "%" + keyword + "%");

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {

                    Car car = new Car();

                    car.setPlateNo(rs.getString("车牌号码"));
                    car.setCarType(rs.getString("车辆类型"));
                    car.setCarColor(rs.getString("车辆颜色"));
                    car.setOwnerId(rs.getString("车主编号"));
                    car.setOwnerName(rs.getString("车主姓名"));

                    cars.add(car);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return cars;
    }

    // 查询全部车牌号码（进场登记时用下拉框选择）
    public List<String> getAllPlateNos() {

        List<String> plateNos = new ArrayList<>();

        String sql = "SELECT 车牌号码 FROM 车辆信息 ORDER BY 车牌号码";

        try (
                Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()
        ) {

            while (rs.next()) {
                plateNos.add(rs.getString("车牌号码"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return plateNos;
    }
}
