package com.parking.dao;

import com.parking.entity.ParkingRecord;
import com.parking.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ParkingRecordDao {

    // 查询全部进出记录
    public List<ParkingRecord> getAllRecords() {

        List<ParkingRecord> records = new ArrayList<>();

        String sql = """
                SELECT
                    r.记录ID,
                    r.车牌号码,
                    o.车主姓名,
                    c.车辆类型,
                    r.进场时间,
                    r.出场时间,
                    r.停车时长,
                    r.停放状态
                FROM 进出记录 r
                INNER JOIN 车辆信息 c ON r.车牌号码 = c.车牌号码
                INNER JOIN 车主信息 o ON c.车主编号 = o.车主编号
                ORDER BY r.记录ID DESC
                """;

        try (
                Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()
        ) {

            while (rs.next()) {
                records.add(readRecord(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return records;
    }

    // 车辆进场登记：新增一条进出记录，出场时间留空表示仍在场内
    public boolean addRecord(String plateNo, Timestamp inTime) {

        String sql = "INSERT INTO 进出记录 (车牌号码, 进场时间, 出场时间) VALUES (?, ?, NULL)";

        try (
                Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {

            pstmt.setString(1, plateNo);
            pstmt.setTimestamp(2, inTime);

            boolean success = pstmt.executeUpdate() > 0;

            if (success) {
                syncRemainSpace();
            }

            return success;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 车辆出场登记：写回出场时间，停车时长和停放状态由触发器自动计算
    public boolean checkOut(int recId) {

        String sql = "UPDATE 进出记录 SET 出场时间 = GETDATE() "
                + "WHERE 记录ID = ? AND 出场时间 IS NULL";

        try (
                Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {

            pstmt.setInt(1, recId);

            boolean success = pstmt.executeUpdate() > 0;

            if (success) {
                syncRemainSpace();
            }

            return success;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 修改进场时间（改错时间时用，停车时长同样由触发器重算）
    public boolean updateInTime(int recId, Timestamp inTime) {

        String sql = "UPDATE 进出记录 SET 进场时间 = ? WHERE 记录ID = ?";

        try (
                Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {

            pstmt.setTimestamp(1, inTime);
            pstmt.setInt(2, recId);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 删除进出记录
    public boolean deleteRecord(int recId) {

        String sql = "DELETE FROM 进出记录 WHERE 记录ID = ?";

        try (
                Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {

            pstmt.setInt(1, recId);

            boolean success = pstmt.executeUpdate() > 0;

            if (success) {
                syncRemainSpace();
            }

            return success;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 按车牌号码（或车主姓名）+ 进场日期查询停车记录
    public List<ParkingRecord> searchRecords(String keyword, String date) {

        List<ParkingRecord> records = new ArrayList<>();

        StringBuilder sql = new StringBuilder("""
                SELECT
                    r.记录ID,
                    r.车牌号码,
                    o.车主姓名,
                    c.车辆类型,
                    r.进场时间,
                    r.出场时间,
                    r.停车时长,
                    r.停放状态
                FROM 进出记录 r
                INNER JOIN 车辆信息 c ON r.车牌号码 = c.车牌号码
                INNER JOIN 车主信息 o ON c.车主编号 = o.车主编号
                WHERE (r.车牌号码 LIKE ? OR o.车主姓名 LIKE ?)
                """);

        boolean hasDate = date != null && !date.trim().isEmpty();

        if (hasDate) {
            sql.append(" AND CAST(r.进场时间 AS DATE) = ?");
        }

        sql.append(" ORDER BY r.记录ID DESC");

        try (
                Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql.toString())
        ) {

            String key = "%" + keyword + "%";

            pstmt.setString(1, key);
            pstmt.setString(2, key);

            if (hasDate) {
                pstmt.setString(3, date.trim());
            }

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {
                    records.add(readRecord(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return records;
    }

    // 停车场总车位
    public int getTotalSpace() {

        String sql = "SELECT 总车位数 FROM 停车场信息 WHERE 记录编号 = 1";

        try (
                Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()
        ) {

            if (rs.next()) {
                return rs.getInt("总车位数");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    // 当前在场车辆数
    public int getInCount() {

        String sql = "SELECT COUNT(*) AS 在场数 FROM 进出记录 WHERE 出场时间 IS NULL";

        try (
                Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()
        ) {

            if (rs.next()) {
                return rs.getInt("在场数");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    // 剩余车位
    public int getRemainSpace() {
        return getTotalSpace() - getInCount();
    }

    // 把剩余车位回写到停车场信息表，保持数据库数据一致
    public void syncRemainSpace() {

        String sql = "UPDATE 停车场信息 SET 剩余车位 = 总车位数 - "
                + "(SELECT COUNT(*) FROM 进出记录 WHERE 出场时间 IS NULL) "
                + "WHERE 记录编号 = 1";

        try (
                Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {

            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 把结果集的一行转换成 ParkingRecord 对象
    private ParkingRecord readRecord(ResultSet rs) throws SQLException {

        ParkingRecord record = new ParkingRecord();

        record.setRecId(rs.getInt("记录ID"));
        record.setPlateNo(rs.getString("车牌号码"));
        record.setOwnerName(rs.getString("车主姓名"));
        record.setCarType(rs.getString("车辆类型"));
        record.setInTime(rs.getTimestamp("进场时间"));
        record.setOutTime(rs.getTimestamp("出场时间"));

        int duration = rs.getInt("停车时长");
        record.setDuration(rs.wasNull() ? null : duration);

        record.setStatus(rs.getString("停放状态"));

        return record;
    }
}
